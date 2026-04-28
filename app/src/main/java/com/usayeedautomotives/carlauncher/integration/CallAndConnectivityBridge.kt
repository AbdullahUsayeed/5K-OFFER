package com.usayeedautomotives.carlauncher.integration

import android.Manifest
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.provider.Settings
import android.telecom.TelecomManager
import android.telephony.TelephonyManager
import android.annotation.SuppressLint
import androidx.core.content.ContextCompat
import androidx.core.content.PermissionChecker

data class TopRailState(
    val networkConnected: Boolean,
    val bluetoothEnabled: Boolean,
    val isRinging: Boolean
)

data class PairedBluetoothDevice(
    val name: String,
    val address: String,
    val bonded: Boolean
)

object CallAndConnectivityBridge {

    @SuppressLint("MissingPermission")
    fun getPairedDevices(context: Context): List<PairedBluetoothDevice> {
        val adapter = context.getSystemService(BluetoothManager::class.java)?.adapter ?: return emptyList()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !hasPermission(context, Manifest.permission.BLUETOOTH_CONNECT)) {
            return emptyList()
        }

        val bondedDevices = runCatching { adapter.bondedDevices }.getOrDefault(emptySet())
        return bondedDevices
            .sortedBy { it.name.orEmpty().lowercase() }
            .map {
                PairedBluetoothDevice(
                    name = it.name?.takeIf { label -> label.isNotBlank() } ?: "Unknown Device",
                    address = it.address ?: "--",
                    bonded = it.bondState == BluetoothDevice.BOND_BONDED
                )
            }
    }

    @SuppressLint("MissingPermission")
    fun reconnectToDevice(context: Context, address: String): ExternalLaunchStatus {
        val adapter = context.getSystemService(BluetoothManager::class.java)?.adapter
            ?: return ExternalLaunchStatus(false, "Bluetooth adapter unavailable.")

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !hasPermission(context, Manifest.permission.BLUETOOTH_CONNECT)) {
            return ExternalLaunchStatus(false, "Grant Bluetooth permission to reconnect devices.")
        }

        val device = runCatching {
            adapter.bondedDevices.firstOrNull { it.address == address }
        }.getOrNull() ?: return ExternalLaunchStatus(false, "Device not found in paired list.")

        return runCatching {
            // Best-effort trigger. Profile-level connect APIs are restricted for third-party apps.
            device.fetchUuidsWithSdp()
            ExternalLaunchStatus(true, "Reconnect request sent to ${device.name ?: "device"}.")
        }.getOrElse {
            openBluetoothSettings(context)
        }
    }

    fun readTopRailState(context: Context): TopRailState {
        return TopRailState(
            networkConnected = isNetworkConnected(context),
            bluetoothEnabled = isBluetoothEnabled(context),
            isRinging = isPhoneRinging(context)
        )
    }

    fun openBluetoothSettings(context: Context): ExternalLaunchStatus {
        val intent = Intent(Settings.ACTION_BLUETOOTH_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return runCatching {
            context.startActivity(intent)
            ExternalLaunchStatus(true, "Open Bluetooth settings to pair your phone.")
        }.getOrElse {
            ExternalLaunchStatus(false, "Unable to open Bluetooth settings.")
        }
    }

    @SuppressLint("MissingPermission")
    fun acceptIncomingCall(context: Context): ExternalLaunchStatus {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !hasPermission(context, Manifest.permission.ANSWER_PHONE_CALLS)) {
            return ExternalLaunchStatus(false, "Grant phone permissions to answer calls.")
        }

        val telecom = context.getSystemService(TelecomManager::class.java)
            ?: return ExternalLaunchStatus(false, "Call service unavailable.")

        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                @Suppress("DEPRECATION")
                telecom.acceptRingingCall()
                ExternalLaunchStatus(true, "Answering call...")
            } else {
                ExternalLaunchStatus(false, "Answer call not supported on this Android version.")
            }
        }.getOrElse {
            ExternalLaunchStatus(false, "Unable to answer call in current role/profile.")
        }
    }

    @SuppressLint("MissingPermission")
    fun declineIncomingCall(context: Context): ExternalLaunchStatus {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !hasPermission(context, Manifest.permission.ANSWER_PHONE_CALLS)) {
            return ExternalLaunchStatus(false, "Grant phone permissions to decline calls.")
        }

        val telecom = context.getSystemService(TelecomManager::class.java)
            ?: return ExternalLaunchStatus(false, "Call service unavailable.")

        return runCatching {
            val didEnd = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                @Suppress("DEPRECATION")
                telecom.endCall()
            } else {
                false
            }
            if (didEnd) {
                ExternalLaunchStatus(true, "Declining call...")
            } else {
                ExternalLaunchStatus(false, "Unable to decline call in current role/profile.")
            }
        }.getOrElse {
            ExternalLaunchStatus(false, "Unable to decline call in current role/profile.")
        }
    }

    private fun isNetworkConnected(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val network = cm.activeNetwork ?: return false
        val capabilities = cm.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    private fun isBluetoothEnabled(context: Context): Boolean {
        val adapter = context.getSystemService(BluetoothManager::class.java)?.adapter ?: return false
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !hasPermission(context, Manifest.permission.BLUETOOTH_CONNECT)) {
            return false
        }
        return adapter.isEnabled
    }

    private fun isPhoneRinging(context: Context): Boolean {
        val tm = context.getSystemService(TelephonyManager::class.java) ?: return false
        if (!hasPermission(context, Manifest.permission.READ_PHONE_STATE)) return false

        return runCatching {
            @Suppress("DEPRECATION")
            tm.callState == TelephonyManager.CALL_STATE_RINGING
        }.getOrDefault(false)
    }

    private fun hasPermission(context: Context, permission: String): Boolean {
        return ContextCompat.checkSelfPermission(context, permission) == PermissionChecker.PERMISSION_GRANTED
    }
}
