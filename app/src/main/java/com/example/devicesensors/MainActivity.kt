package com.example.devicesensors

import android.annotation.SuppressLint
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.util.Timer
import java.util.TimerTask

class MainActivity : AppCompatActivity(), SensorEventListener {

    private lateinit var sensorManager: SensorManager

    private var accelerometer: Sensor? = null
    private var gyroscope: Sensor? = null
    private var lightSensor: Sensor? = null

    private lateinit var sensorListView: ListView
    private lateinit var accelText: TextView
    private lateinit var gyroText: TextView
    private lateinit var lightText: TextView

    private var accelValues = FloatArray(3)
    private var gyroValues = FloatArray(3)
    private var lightValue = 0f

    private lateinit var updateTimer: Timer

    @SuppressLint("SetTextI18n")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        sensorListView = findViewById(R.id.sensorList)
        accelText = findViewById(R.id.accelText)
        gyroText = findViewById(R.id.gyroText)
        lightText = findViewById(R.id.lightText)

        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager

        val sensors = sensorManager.getSensorList(Sensor.TYPE_ALL)
        val sensorDescriptions = sensors.map { sensor ->
            "Name: ${sensor.name}\nType: ${sensor.stringType}"
        }

        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, sensorDescriptions)
        sensorListView.adapter = adapter

        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        gyroscope = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
        lightSensor = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT)

        if (accelerometer == null) accelText.text = "Accelerometer is not available"
        if (gyroscope == null) gyroText.text = "Gyroscope is not available"
        if (lightSensor == null) lightText.text = "Light sensor is not available"
    }

    override fun onResume() {
        super.onResume()

        accelerometer?.let {
            sensorManager.registerListener(
                this,
                it,
                SensorManager.SENSOR_DELAY_NORMAL
            )
        }
        gyroscope?.let {
            sensorManager.registerListener(
                this,
                it,
                SensorManager.SENSOR_DELAY_NORMAL
            )
        }
        lightSensor?.let {
            sensorManager.registerListener(
                this,
                it,
                SensorManager.SENSOR_DELAY_NORMAL
            )
        }

        updateTimer = Timer()
        updateTimer.schedule(object : TimerTask() {
            @SuppressLint("SetTextI18n")
            override fun run() {
                runOnUiThread {
                    accelerometer?.let {
                        accelText.text = """
                            Accelerometer
                            X: ${"%.2f".format(accelValues[0])}
                            Y: ${"%.2f".format(accelValues[1])}
                            Z: ${"%.2f".format(accelValues[2])}
                        """.trimIndent()
                    }

                    gyroscope?.let {
                        gyroText.text = """
                            Gyroscope
                            X: ${"%.2f".format(gyroValues[0])}
                            Y: ${"%.2f".format(gyroValues[1])}
                            Z: ${"%.2f".format(gyroValues[2])}
                        """.trimIndent()
                    }

                    lightSensor?.let {
                        lightText.text = "Light: ${"%.2f".format(lightValue)} lux"
                    }
                }
            }
        }, 0, 1000)
    }

    override fun onSensorChanged(event: SensorEvent) {
        when (event.sensor.type) {
            Sensor.TYPE_ACCELEROMETER -> accelValues = event.values.clone()
            Sensor.TYPE_GYROSCOPE -> gyroValues = event.values.clone()
            Sensor.TYPE_LIGHT -> lightValue = event.values[0]
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
        updateTimer.cancel()
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // Можно добавить реакцию на изменение точности
    }
}