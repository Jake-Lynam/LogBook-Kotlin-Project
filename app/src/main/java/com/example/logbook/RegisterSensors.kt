package com.example.logbook

import android.hardware.Sensor
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

@Composable
fun RegisterSensors(
    manager: SensorManager,
    sensors: List<Sensor?>,
    listener: SensorEventListener
) {
    val owner = LocalLifecycleOwner.current
    DisposableEffect(manager, owner, sensors, listener) {
        fun startListening() {
            sensors.filterNotNull().forEach { sensor ->
                manager.registerListener(
                    listener, sensor, SensorManager.SENSOR_DELAY_UI
                )
            }
        }
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> startListening()
                Lifecycle.Event.ON_STOP -> manager.unregisterListener(listener)
                else -> Unit
            }
        }
        owner.lifecycle.addObserver(observer)
        // The effect can enter after ON_START has already happened.
        if (owner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) {
            startListening()
        }
        onDispose {
            owner.lifecycle.removeObserver(observer)
            manager.unregisterListener(listener)
        }
    }
}
