<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
    <head>
        <title>Smart Cage Monitor</title>
        <!-- Bootstrap CSS -->
        <link 
            rel="stylesheet" 
            href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css">
        <!-- jQuery -->
        <script src="https://code.jquery.com/jquery-3.6.0.min.js"></script>
        <!-- Bootstrap JS -->
        <script 
            src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js">
        </script>

        <style>
            body {
                background-color: #f5f5f5;
                margin: 0;
                padding: 20px;
                font-family: system-ui, -apple-system, sans-serif;
            }

            h1, h2, h3, p {
                margin: 0;
                padding: 0;
            }

            .section {
                display: none;
                margin-top: 20px;
            }

            /* Status Bar (Cage, Sensor, Actuator) */
            .selection-status-box {
                display: flex;
                align-items: center;
                gap: 30px;
                background: #fff;
                padding: 12px 20px;
                margin-bottom: 20px;
                border-radius: 8px;
                box-shadow: 0 1px 3px rgba(0,0,0,0.1);
                font-size: 1rem;
            }
            #selectedCageInfo {
                border-left: 4px solid #0d6efd;
                padding-left: 8px;
                font-weight: 500;
            }

            /* Camera 60vh */
            .camera-container {
                background: #4a5568;
                border-radius: 8px;
                position: relative;
                width: 100%;
                height: 60vh;
                display: flex;
                align-items: center;
                justify-content: center;
                margin-bottom: 1rem;
            }
            .camera-container p {
                color: white;
                font-size: 1.25rem;
                font-weight: 600;
            }
            .fullscreen-btn {
                position: absolute;
                bottom: 10px;
                right: 10px;
                background: rgba(255,255,255,0.2);
                border: none;
                color: white;
                padding: 8px;
                border-radius: 4px;
                cursor: pointer;
                transition: transform 0.2s;
            }
            .fullscreen-btn:hover {
                transform: scale(1.07);
            }
            .fullscreen-btn:active {
                transform: scale(0.95);
            }

            /* Pet Status Box */
            .status-box {
                background: #fff;
                border-radius: 8px;
                box-shadow: 0 1px 3px rgba(0,0,0,0.1);
                padding: 20px;
                margin-bottom: 1rem;
                width: 100%;
            }
            .pet-status {
                display: flex;
                align-items: center;
                gap: 15px;
            }
            .pet-avatar {
                width: 64px;
                height: 64px;
                background: #ffd700;
                border-radius: 50%;
                flex-shrink: 0;
            }
            .pet-info {
                display: flex;
                justify-content: space-between;
                width: 100%;
                margin-right: 20px;
                align-items: center;
            }
            .pet-info h3 {
                margin: 0;
                font-size: 1.3rem;
            }
            .hamster-state {
                font-size: 1.4rem;
                font-weight: 700;
            }

            /* Buttons (Back and Stats) */
            .monitor-left-buttons {
                display: flex;
                gap: 10px;
                margin-top: auto;
            }
            button {
                transition: transform 0.2s, opacity 0.2s;
            }
            button:hover {
                transform: scale(1.03);
            }
            button:active {
                transform: scale(0.95);
            }
            .stats-button, .back-button {
                padding: 12px 24px;
                border-radius: 6px;
                font-size: 1.1rem;
                font-weight: 500;
                border: none;
                cursor: pointer;
                color: #fff;
            }
            .stats-button {
                background: #0d6efd;
            }
            .back-button {
                background: #6b7280;
            }

            /* Feeding Mode Section */
            .feeding-mode-header {
                display: flex;
                align-items: center;
                justify-content: space-between;
                margin-bottom: 0.5rem;
            }
            .feeding-mode-title {
                font-weight: 700;
                font-size: 1.3rem;
            }
            .help-button {
                background: #e2e2e2;
                border: none;
                border-radius: 50%;
                width: 60px;
                height: 60px;
                font-size: 2rem;
                font-weight: 700;
                color: #000;
                display: flex;
                align-items: center;
                justify-content: center;
                cursor: pointer;
            }
            .help-button:hover {
                transform: scale(1.07);
            }
            .help-button:active {
                transform: scale(0.95);
            }

            .feeding-mode-row {
                display: flex;
                align-items: center;
                gap: 0.75rem;
                margin-bottom: 1rem;
            }
            .feeding-mode-row span {
                font-size: 1.2rem;
            }
            .form-check.form-switch .form-check-input {
                width: 3.5rem;
                height: 1.75rem;
                margin-left: -2rem !important;
                transform: scale(1.3);
            }

            /* Level Bars */
            .bars-container {
                display: flex;
                justify-content: center;
                gap: 40px;
                margin-bottom: 1rem;
            }
            .level-bar {
                width: 160px;
                height: 540px;
                background: #1f2937;
                border-radius: 8px;
                position: relative;
                overflow: hidden;
            }
            .level-fill {
                position: absolute;
                bottom: 0;
                width: 100%;
                transition: height 0.3s;
            }
            .water-fill {
                background: #22d3ee;
                height: 75%;
            }
            .food-fill {
                background: #fb923c;
                height: 45%;
            }
            .level-label {
                text-align: center;
                margin-top: 8px;
                font-size: 1.3rem;
                font-weight: 600;
            }

            /* Controls (Feed & Light) */
            .control-buttons {
                display: flex;
                gap: 20px;
                margin-top: 20px;
                justify-content: center;
            }
            .feed-button, .light-button {
                padding: 16px 32px;
                border-radius: 8px;
                font-weight: 600;
                font-size: 1.1rem;
                border: none;
                cursor: pointer;
                display: flex;
                align-items: center;
                gap: 10px;
            }
            .feed-button {
                background: #fb923c;
                color: #fff;
            }
            .light-button {
                background: #bcbcbc;
                color: #333;
            }
            .light-on {
                background: #ffeb3b !important;
                color: #333 !important;
            }
            .light-status {
                font-weight: 600;
            }
            .disabled-button {
                background: #999 !important;
                opacity: 0.5 !important;
                cursor: not-allowed !important;
            }

            /* Help Popup */
            .help-popup {
                position: fixed;
                top: 50%;
                left: 50%;
                width: 300px;
                transform: translate(-50%, -50%);
                background: #fff;
                border: 2px solid #ccc;
                border-radius: 8px;
                padding: 16px;
                display: none;
                z-index: 9999;
            }
            .help-popup p {
                margin: 0;
            }
            .help-popup-close {
                margin-top: 10px;
                background: #6b7280;
                color: #fff;
                border: none;
                padding: 8px 16px;
                border-radius: 6px;
                cursor: pointer;
            }

            /* Tables for Stats */
            table {
                width: 100%;
                border-collapse: collapse;
                margin-bottom: 20px;
                background: white;
                border-radius: 8px;
                overflow: hidden;
            }
            th, td {
                padding: 12px;
                text-align: left;
                border-bottom: 1px solid #e2e8f0;
            }
            th {
                background: #f8fafc;
                font-weight: 500;
            }
            tr:last-child td {
                border-bottom: none;
            }
            .nav-buttons {
                margin-top: 20px;
                display: flex;
                gap: 10px;
            }
        </style>

        <script>
            let lastFeedTime = 0;
            const FEED_COOLDOWN_MS = 3000;

            let lastLightTime = 0;
            const LIGHT_COOLDOWN_MS = 1100;

            let currentCageId = null;
            let updateBarsInterval = null;
            let updateStatusInterval = null;

            $(document).ready(function () {
                $("#cagesSection").show();
                loadCages();

                $("#modeSwitch").on("change", function () {
                    if ($(this).is(":checked")) {
                        console.log("Manual mode activated");
                        $(".feed-button")
                                .removeClass("disabled-button")
                                .prop("disabled", false);
                    } else {
                        console.log("Automatic mode activated");
                        $(".feed-button")
                                .addClass("disabled-button")
                                .prop("disabled", true);
                    }
                });

                $(".help-button").click(function () {
                    $(".help-popup").show();
                });
                $(".help-popup-close").click(function () {
                    $(".help-popup").hide();
                });

                $(".feed-button").click(function () {
                    if ($(this).prop("disabled")) return;

                    let now = Date.now();
                    if (now - lastFeedTime < FEED_COOLDOWN_MS) {
                        return;
                    }
                    lastFeedTime = now;

                    console.log("Feeding pet...");
                    activateActuator(currentCageId, 1, 1, "1"); // Actuator ID 1, Type 1 (Motor)
                });

                $(document).on("click", ".light-button", function () {
                    let now = Date.now();
                    if (now - lastLightTime < LIGHT_COOLDOWN_MS) {
                        return;
                    }
                    lastLightTime = now;

                    $(this).toggleClass("light-on");
                    let isOn = $(this).hasClass("light-on");
                    if (isOn) {
                        $(this).find(".light-status").text("LIGHT : ON");
                    } else {
                        $(this).find(".light-status").text("LIGHT : OFF");
                    }

                    activateActuator(currentCageId, 2, 2, isOn ? "1" : "0"); // Actuator ID 2, Type 2 (Light)
                });
            });

            function activateActuator(cageId, actuatorId, actuatorType, action) {
                $.ajax({
                    url: "<%=request.getContextPath()%>/api/actuators/trigger",
                    type: "POST",
                    data: {
                        cageId: cageId,
                        actuatorId: actuatorId,
                        actuatorType: actuatorType,
                        accion: action
                    },
                    success: function (response) {
                        console.log("Actuator triggered:", response);
                    },
                    error: function (xhr, status, error) {
                        console.error("Error triggering actuator:", error);
                    }
                });
            }

            function loadCages() {
                $.ajax({
                    url: "<%=request.getContextPath()%>/api/cages",
                    type: "GET",
                    dataType: "json",
                    success: function (response) {
                        $("#cagesTableBody").empty();
                        $.each(response, function (index, cage) {
                            let newRow = "<tr>" +
                                    "<td>" + window.escape(cage.name) + "</td>" +
                                    "<td><button class='btn btn-sm btn-primary' onclick='showMonitor(" + cage.id + ", \"" + window.escape(cage.name) + "\")'>Select</button></td>" +
                                    "</tr>";
                            $("#cagesTableBody").append(newRow);
                        });
                    },
                    error: function (err) {
                        console.log("Error loading cages:", err);
                    }
                });
            }

            function showMonitor(cageId, cageName) {
                currentCageId = cageId;
                $("#selectedCageInfo").text("Selected Cage: " + decodeURIComponent(cageName) + " (ID: " + cageId + ")");
                $("#selectedSensorInfo").text("No sensor selected");
                $("#selectedActuatorInfo").text("No actuator selected");

                $(".pet-info h3").text(decodeURIComponent(cageName));
                $(".hamster-state").text("Happy");

                $("#modeSwitch").prop("checked", false).trigger("change");

                startUpdatingBarsAndStatus();

                $("#cagesSection").hide();
                $("#monitorSection").show();
            }

            function startUpdatingBarsAndStatus() {
                if (updateBarsInterval) clearInterval(updateBarsInterval);
                if (updateStatusInterval) clearInterval(updateStatusInterval);

                updateBarsInterval = setInterval(function () {
                    updateLastMeasurementsFromCage(currentCageId);
                }, 1050);

                updateStatusInterval = setInterval(function () {
                    updateHamsterStatus(currentCageId);
                }, 5000);
            }

            // Maps string payload from Arduino to UI percentage heights
            function mapStringToFillPercentage(valueString) {
                if (!valueString) return 0;
                let val = valueString.toString().toLowerCase();
                if (val.includes("full")) return 100;
                if (val.includes("high")) return 75;
                if (val.includes("medium")) return 50;
                if (val.includes("low")) return 25;
                if (val.includes("empty")) return 5;
                if (!isNaN(val)) {
                    // Fallback to numeric mapping if Arduino sends raw numbers
                    let num = parseFloat(val);
                    if (num <= 7) return ((7 - num) / 7) * 100;
                    return (num / 4095) * 100;
                }
                return 0;
            }

            function updateLastMeasurementsFromCage(cageId) {
                $.ajax({
                    url: "<%=request.getContextPath()%>/api/cages/measurements/latest",
                    type: "GET",
                    data: {cageId: cageId},
                    dataType: "json",
                    success: function (response) {
                        // Sensor 1: Water
                        let sensor1 = response.find(m => m.sensorId === 1);
                        if (sensor1 && sensor1.value) {
                            let pct = mapStringToFillPercentage(sensor1.value);
                            $(".water-fill").css("height", pct + "%");
                        }
                        
                        // Sensor 5: Food Distance
                        let sensor5 = response.find(m => m.sensorId === 5);
                        if (sensor5 && sensor5.value) {
                            let pct = mapStringToFillPercentage(sensor5.value);
                            $(".food-fill").css("height", pct + "%");
                        }
                    },
                    error: function (err) {
                        console.log("Error loading latest measurements:", err);
                    }
                });
            }

            function updateHamsterStatus(cageId) {
                $.ajax({
                    url: "<%=request.getContextPath()%>/api/cages/status",
                    type: "GET",
                    data: {cageId: cageId},
                    dataType: "json",
                    success: function (resp) {
                        if (resp.estados && resp.estados.length > 0) {
                            let finalState = resp.estados.join(" & ");
                            $(".hamster-state").text(finalState);
                        } else {
                            $(".hamster-state").text("Normal");
                        }
                    },
                    error: function (err) {
                        console.log("Error loading pet status:", err);
                    }
                });
            }

            function goBackToCages() {
                $("#selectedCageInfo").text("No Cage Selected");
                $("#selectedSensorInfo").text("No sensor selected");
                $("#selectedActuatorInfo").text("No actuator selected");
                $(".pet-info h3").text("No Cage");
                $(".hamster-state").text("Happy");

                if (updateBarsInterval) clearInterval(updateBarsInterval);
                if (updateStatusInterval) clearInterval(updateStatusInterval);

                $("#measurementsSection, #activationsSection, #sensorsAndActuatorsSection, #monitorSection").hide();
                $("#cagesSection").show();
            }

            function showStatistics() {
                $("#monitorSection").hide();
                $("#sensorsAndActuatorsSection").show();
                loadSensors(currentCageId);
                loadActuators(currentCageId);
            }
            function goBackToMonitor() {
                $("#sensorsAndActuatorsSection").hide();
                $("#monitorSection").show();
            }

            function loadSensors(cageId) {
                $.ajax({
                    url: "<%=request.getContextPath()%>/api/cages/sensors",
                    type: "GET",
                    data: {cageId: cageId},
                    dataType: "json",
                    success: function (response) {
                        $("#sensorsTableBody").empty();
                        $.each(response, function (index, sensor) {
                            let sensorName = window.escape(sensor.sensorTypeName || "Unknown");
                            let newRow = "<tr>" +
                                    "<td>" + sensor.id + " (" + decodeURIComponent(sensorName) + ")</td>" +
                                    "<td><button class='btn btn-sm btn-primary' onclick='selectSensor("
                                    + sensor.id + ", \"" + sensorName + "\")'>View Data</button></td>" +
                                    "</tr>";
                            $("#sensorsTableBody").append(newRow);
                        });
                    },
                    error: function (err) {
                        console.log("Error loading sensors:", err);
                    }
                });
            }

            function loadActuators(cageId) {
                $.ajax({
                    url: "<%=request.getContextPath()%>/api/cages/actuators",
                    type: "GET",
                    data: {cageId: cageId},
                    dataType: "json",
                    success: function (response) {
                        $("#actuatorsTableBody").empty();
                        $.each(response, function (index, actuator) {
                            let actuatorName = window.escape(actuator.actuatorTypeName || "Unknown");
                            let newRow = "<tr>" +
                                    "<td>" + actuator.id + " (" + decodeURIComponent(actuatorName) + ")</td>" +
                                    "<td><button class='btn btn-sm btn-success' onclick='selectActuator("
                                    + actuator.id + ", \"" + actuatorName + "\")'>View Log</button></td>" +
                                    "</tr>";
                            $("#actuatorsTableBody").append(newRow);
                        });
                    },
                    error: function (err) {
                        console.log("Error loading actuators:", err);
                    }
                });
            }

            function selectSensor(sensorId, sensorTypeName) {
                $("#selectedSensorInfo").text("Selected Sensor: ID=" + sensorId + " (" + decodeURIComponent(sensorTypeName) + ")");
                $("#selectedActuatorInfo").text("No actuator selected");
                $("#sensorsAndActuatorsSection").hide();
                $("#measurementsSection").show();
                loadMeasurementsFromSensor(sensorId, decodeURIComponent(sensorTypeName));
            }
            
            function loadMeasurementsFromSensor(sensorId, sensorTypeName) {
                $.ajax({
                    url: "<%=request.getContextPath()%>/api/sensors/measurements",
                    type: "GET",
                    data: {sensorId: sensorId},
                    dataType: "json",
                    success: function (response) {
                        $("#measurementsTableBody").empty();
                        if (response.length === 0) {
                            let row = "<tr><td colspan='2'>No measurements recorded for (" + sensorTypeName + ")</td></tr>";
                            $("#measurementsTableBody").append(row);
                        } else {
                            $.each(response, function (index, m) {
                                let row = "<tr>" +
                                        "<td>" + new Date(m.recordedAt).toLocaleString() + "</td>" +
                                        "<td>" + m.value + "</td>" +
                                        "</tr>";
                                $("#measurementsTableBody").append(row);
                            });
                        }
                    },
                    error: function (err) {
                        console.log("Error loading measurements:", err);
                    }
                });
            }

            function selectActuator(actuatorId, actuatorTypeName) {
                $("#selectedActuatorInfo").text("Selected Actuator: ID=" + actuatorId + " (" + decodeURIComponent(actuatorTypeName) + ")");
                $("#selectedSensorInfo").text("No sensor selected");
                $("#sensorsAndActuatorsSection").hide();
                $("#activationsSection").show();
                loadActivationsFromActuator(actuatorId, decodeURIComponent(actuatorTypeName));
            }
            
            function loadActivationsFromActuator(actuatorId, actuatorTypeName) {
                $.ajax({
                    url: "<%=request.getContextPath()%>/api/actuators/activations",
                    type: "GET",
                    data: {actuatorId: actuatorId},
                    dataType: "json",
                    success: function (response) {
                        $("#activationsTableBody").empty();
                        if (response.length === 0) {
                            let row = "<tr><td>No triggers logged for (" + actuatorTypeName + ")</td></tr>";
                            $("#activationsTableBody").append(row);
                        } else {
                            $.each(response, function (index, act) {
                                let row = "<tr>" +
                                        "<td>" + new Date(act.recordedAt).toLocaleString() + "</td>" +
                                        "</tr>";
                                $("#activationsTableBody").append(row);
                            });
                        }
                    },
                    error: function (err) {
                        console.log("Error loading activations:", err);
                    }
                });
            }
            
            function goBackToSensorsAndActuators() {
                $("#measurementsSection, #activationsSection").hide();
                $("#sensorsAndActuatorsSection").show();
            }
        </script>
    </head>
    <body>
        <h1>Smart Cage Monitor</h1>

        <!-- Status Bar -->
        <div class="selection-status-box">
            <span id="selectedCageInfo">No Cage Selected</span>
            <span id="selectedSensorInfo">No sensor selected</span>
            <span id="selectedActuatorInfo">No actuator selected</span>
        </div>

        <!-- Cages List Section -->
        <div id="cagesSection" class="section">
            <h2>Select a Cage</h2>
            <table>
                <thead>
                    <tr>
                        <th>Name</th>
                        <th>Action</th>
                    </tr>
                </thead>
                <tbody id="cagesTableBody"></tbody>
            </table>
        </div>

        <!-- Monitor View Section -->
        <div id="monitorSection" class="section">
            <div class="row" style="margin-bottom: 0;">
                <div class="col-12 col-md-6 d-flex flex-column">
                    <div class="camera-container">
                        <p>
                            <a href="http://YOUR_CAMERA_IP" target="_blank" class="camera-link" style="color: white; text-decoration: none;">
                                CAMERA FEED
                            </a>
                        </p>
                        <button class="fullscreen-btn">
                            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" 
                                 stroke="currentColor" stroke-width="2">
                            <path d="M15 3h6v6M9 21H3v-6M21 3l-7 7M3 21l7-7"/>
                            </svg>
                        </button>
                    </div>

                    <!-- Pet Status Box -->
                    <div class="status-box">
                        <div class="pet-status">
                            <div class="pet-avatar"></div>
                            <div class="pet-info">
                                <h3>Hamsty</h3>
                                <p class="m-0">Status: <span class="hamster-state">Happy</span></p>
                            </div>
                        </div>
                    </div>

                    <!-- Main Navigation Buttons -->
                    <div class="monitor-left-buttons">
                        <button class="back-button" onclick="goBackToCages()">Back to Cages</button>
                        <button class="stats-button" onclick="showStatistics()">View Statistics</button>
                    </div>
                </div>

                <!-- RIGHT COLUMN -->
                <div class="col-12 col-md-6 right-column">
                    <!-- Feeding Mode Configuration -->
                    <div class="feeding-mode-header">
                        <span class="feeding-mode-title">Feeding Strategy</span>
                        <button class="help-button">?</button>
                    </div>

                    <div class="feeding-mode-row">
                        <span>Automatic</span>
                        <div class="form-check form-switch">
                            <input class="form-check-input" type="checkbox" id="modeSwitch">
                        </div>
                        <span>Manual</span>
                    </div>

                    <!-- Status Bars -->
                    <div class="bars-container">
                        <div>
                            <div class="level-bar">
                                <div class="level-fill water-fill"></div>
                            </div>
                            <div class="level-label">Water</div>
                        </div>
                        <div>
                            <div class="level-bar">
                                <div class="level-fill food-fill"></div>
                            </div>
                            <div class="level-label">Food</div>
                        </div>
                    </div>

                    <!-- Hardware Control Buttons -->
                    <div class="control-buttons">
                        <button class="feed-button disabled-button" disabled>
                            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" 
                                 stroke="currentColor" stroke-width="2">
                            <path d="M2 16h20M2 8h20M2 12h20"/>
                            </svg>
                            FEED PET
                        </button>

                        <button class="light-button">
                            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" 
                                 stroke="currentColor" stroke-width="2">
                            <circle cx="12" cy="12" r="5"/>
                            <path d="M12 1v2M12 21v2M4.22 4.22l1.42 1.42M18.36 18.36l1.42 1.42M1 12h2M21 12h2M4.22 19.78l1.42-1.42M18.36 5.64l1.42-1.42"/>
                            </svg>
                            <span class="light-status">LIGHT : OFF</span>
                        </button>
                    </div>
                </div>
            </div>
        </div>

        <!-- HELP POPUP MODAL -->
        <div class="help-popup">
            <p><strong>Info:</strong> Switch the feeding strategy to "Manual" in order to dispense pet food directly.</p>
            <button class="help-popup-close">Close</button>
        </div>

        <!-- Statistics: Sensors and Actuators -->
        <div id="sensorsAndActuatorsSection" class="section">
            <h2>Hardware Sensors</h2>
            <table>
                <thead>
                    <tr>
                        <th>Device Identity</th>
                        <th>Actions</th>
                    </tr>
                </thead>
                <tbody id="sensorsTableBody"></tbody>
            </table>

            <h2 class="mt-4">Actuators and Control Elements</h2>
            <table>
                <thead>
                    <tr>
                        <th>Device Identity</th>
                        <th>Actions</th>
                    </tr>
                </thead>
                <tbody id="actuatorsTableBody"></tbody>
            </table>
            <div class="nav-buttons">
                <button class="back-button" onclick="goBackToMonitor()">Back to Monitor</button>
                <button class="back-button" onclick="goBackToCages()">Back to Dashboard</button>
            </div>
        </div>

        <!-- Log Views: Measurements -->
        <div id="measurementsSection" class="section">
            <h2>Sensor Measurement Logs</h2>
            <table>
                <thead>
                    <tr>
                        <th>Timestamp</th>
                        <th>Recorded Value</th>
                    </tr>
                </thead>
                <tbody id="measurementsTableBody"></tbody>
            </table>
            <div class="nav-buttons">
                <button class="back-button" onclick="goBackToSensorsAndActuators()">Back to Hardware Selection</button>
                <button class="back-button" onclick="goBackToCages()">Back to Dashboard</button>
            </div>
        </div>

        <!-- Log Views: Activations -->
        <div id="activationsSection" class="section">
            <h2>Device Actuation Logs</h2>
            <table>
                <thead>
                    <tr>
                        <th>Timestamp Details</th>
                    </tr>
                </thead>
                <tbody id="activationsTableBody"></tbody>
            </table>
            <div class="nav-buttons">
                <button class="back-button" onclick="goBackToSensorsAndActuators()">Back to Hardware Selection</button>
                <button class="back-button" onclick="goBackToCages()">Back to Dashboard</button>
            </div>
        </div>
    </body>
</html>
