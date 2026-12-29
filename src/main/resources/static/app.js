
"use strict";

const API_BASE = "/api";
const REFRESH_INTERVAL = 2000;

let devices = [];
let sensors = [];
let selectedDeviceId = null;

let isRefreshing = false;
let isActionPending = false;

// HTTP communication

async function apiRequest(endpoint, options = {}) {
    const response = await fetch(
        `${API_BASE}${endpoint}`,
        options
    );

    if (!response.ok) {
        throw new Error(
            `HTTP error: ${response.status}`
        );
    }

    return response;
}

// Retrieve simulation data

async function loadSimulationData() {
    const [deviceResponse, sensorResponse] =
        await Promise.all([
            apiRequest("/devices"),
            apiRequest("/sensors")
        ]);

    const [deviceData, sensorData] =
        await Promise.all([
            deviceResponse.json(),
            sensorResponse.json()
        ]);

    devices = deviceData;
    sensors = sensorData;

    devices.sort((a, b) =>
        a.deviceId.localeCompare(b.deviceId)
    );

    if (
        !devices.some(
            device => device.deviceId === selectedDeviceId
        )
    ) {
        selectedDeviceId = devices[0]?.deviceId ?? null;
    }
}


// SVG configuration

const SVG_NS = "http://www.w3.org/2000/svg";

function createSvgElement(tag, attributes = {}, text = null) {
    const element = document.createElementNS(SVG_NS, tag);

    for (const [name, value] of Object.entries(attributes)) {
        element.setAttribute(name, value);
    }

    if (text !== null) {
        element.textContent = text;
    }

    return element;
}

// Network topology

function renderTopology() {
    const svg = document.getElementById("network-topology");

    svg.replaceChildren();

    const columns = 3;
    const nodeWidth = 210;
    const nodeHeight = 100;
    const rowCount = Math.ceil(devices.length / columns);

    svg.setAttribute(
        "viewBox",
        `0 0 900 ${Math.max(500, 220 + rowCount * 150)}`
    );

    // Central simulation controller

    const controller = createSvgElement("g");

    controller.appendChild(
        createSvgElement("rect", {
            x: 310,
            y: 30,
            width: 280,
            height: 80,
            rx: 10,
            fill: "#1c2a3d",
            stroke: "#38bdf8"
        })
    );

    controller.appendChild(
        createSvgElement("text", {
            x: 450,
            y: 62,
            "text-anchor": "middle",
            class: "node-title"
        }, "Simulation Controller")
    );

    controller.appendChild(
        createSvgElement("text", {
            x: 450,
            y: 85,
            "text-anchor": "middle",
            class: "node-subtitle"
        }, "Distributed Embedded Systems")
    );

    svg.appendChild(controller);

    // Generate device nodes

    devices.forEach((device, index) => {
        const row = Math.floor(index / columns);
        const column = index % columns;

        const devicesInRow = Math.min(
            columns,
            devices.length - row * columns
        );

        const spacing = 280;

        const centerX =
            450 - ((devicesInRow - 1) * spacing) / 2
            + column * spacing;

        const x = centerX - nodeWidth / 2;
        const y = 200 + row * 150;

        const state = device.state.toLowerCase();

        // Connection line

        const link = createSvgElement("path", {
            d: `M 450 110 V 150 H ${centerX} V ${y}`,
            class: `network-link ${state}`
        });

        svg.insertBefore(link, controller);

        // Device group

        const group = createSvgElement("g", {
            class: `device-node ${state}`,
            tabindex: "0",
            role: "button",
            "aria-label": `Select ${device.deviceId}`
        });

        if (device.deviceId === selectedDeviceId) {
            group.classList.add("selected");
        }

        group.appendChild(
            createSvgElement("rect", {
                x: x,
                y: y,
                width: nodeWidth,
                height: nodeHeight,
                rx: 10
            })
        );

        // State indicator

        group.appendChild(
            createSvgElement("circle", {
                cx: x + 20,
                cy: y + 23,
                r: 5,
                fill: "currentColor"
            })
        );

        // Device ID

        group.appendChild(
            createSvgElement("text", {
                x: centerX,
                y: y + 28,
                "text-anchor": "middle",
                class: "node-title"
            }, device.deviceId)
        );

        // Connected sensors

        const deviceSensors = sensors.filter(
            sensor => sensor.deviceId === device.deviceId
        );

        const sensorTypes = [
            ...new Set(deviceSensors.map(sensor => sensor.type))
        ];

        const description = sensorTypes.length > 0
            ? sensorTypes.join(" / ")
            : "No sensors";

        group.appendChild(
            createSvgElement("text", {
                x: centerX,
                y: y + 53,
                "text-anchor": "middle",
                class: "node-subtitle"
            }, description)
        );

        // Device state

        group.appendChild(
            createSvgElement("text", {
                x: centerX,
                y: y + 79,
                "text-anchor": "middle",
                class: "node-state"
            }, device.state)
        );

        // Device selection

        function selectDevice() {
            selectedDeviceId = device.deviceId;

            renderTopology();
            renderDeviceInspector();
        }

        group.addEventListener("click", selectDevice);

        group.addEventListener("keydown", event => {
            if (event.key === "Enter" || event.key === " ") {
                event.preventDefault();
                selectDevice();
            }
        });

        svg.appendChild(group);
    });
}


// Formatting helpers

function formatTimestamp(timestamp) {
    if (!timestamp) {
        return "--";
    }

    return new Date(timestamp).toLocaleTimeString(
        "en-GB"
    );
}

function formatSensorValue(sensor) {
    const units = {
        TEMPERATURE: "°C",
        HUMIDITY: "%",
        LIGHT: "lx"
    };

    const unit = units[sensor.type] ?? "";

    return `${sensor.measurementValue.toFixed(2)} ${unit}`;
}

// HTML element helper

function createElement(tag, className = "", text = "") {
    const element = document.createElement(tag);

    if (className) {
        element.className = className;
    }

    element.textContent = text;

    return element;
}

// Metric progress bar

function createMetric(label, value, fillClass) {
    const metric = createElement("div", "metric");

    const header = createElement("div", "metric-header");

    header.append(
        createElement("span", "", label),
        createElement("span", "", `${value.toFixed(1)}%`)
    );

    const track = createElement("div", "metric-track");

    const fill = createElement(
        "div",
        `metric-fill ${fillClass}`
    );

    fill.style.width =
        `${Math.max(0, Math.min(100, value))}%`;

    track.appendChild(fill);

    metric.append(header, track);

    return metric;
}

// Device information row

function createDetailRow(label, value) {
    const row = createElement("div", "detail-row");

    row.append(
        createElement("span", "detail-label", label),
        createElement("span", "", String(value))
    );

    return row;
}


// Device inspector

function renderDeviceInspector() {
    const container = document.getElementById(
        "device-details"
    );

    const failButton = document.getElementById(
        "fail-button"
    );

    const recoverButton = document.getElementById(
        "recover-button"
    );

    container.replaceChildren();

    const device = devices.find(
        item => item.deviceId === selectedDeviceId
    );

    if (!device) {
        container.appendChild(
            createElement("p", "", "Select a device.")
        );

        failButton.disabled = true;
        recoverButton.disabled = true;

        return;
    }

    const state = device.state.toLowerCase();

    container.append(
        createElement(
            "div",
            "device-heading",
            device.deviceId
        ),

        createElement(
            "div",
            state,
            device.state
        ),

        createElement(
            "p",
            "",
            device.individualName
        ),

        createMetric(
            "Battery level",
            device.batteryPercent,
            "battery-fill"
        ),

        createMetric(
            "CPU load",
            device.cpuLoad,
            "cpu-fill"
        ),

        createDetailRow(
            "Free memory",
            `${device.freeMemory} KB`
        ),

        createDetailRow(
            "Last heartbeat",
            formatTimestamp(device.lastHeartbeat)
        )
    );

    const deviceSensors = sensors.filter(
        sensor => sensor.deviceId === device.deviceId
    );

    container.appendChild(
        createDetailRow(
            "Connected sensors",
            deviceSensors.length
        )
    );

    deviceSensors.forEach(sensor => {
        const value = formatSensorValue(sensor);

        const row = createDetailRow(
            sensor.type,
            device.state === "FAILED"
                ? `${value} (stale)`
                : value
        );

        if (device.state === "FAILED") {
            row.classList.add("stale");
        }

        container.appendChild(row);
    });

    failButton.disabled =
        isActionPending || device.state === "FAILED";

    recoverButton.disabled =
        isActionPending ||
        device.state !== "FAILED" ||
        device.batteryPercent <= 0;
}


// System summary

function renderSummary() {
    const totalDevices = devices.length;

    const availableDevices = devices.filter(
        device => device.state === "OPERATIONAL"
    ).length;

    const failedDevices = devices.filter(
        device => device.state === "FAILED"
    ).length;

    const activeSensors = sensors.filter(sensor =>
        devices.some(device =>
            device.deviceId === sensor.deviceId &&
            device.state === "OPERATIONAL"
        )
    ).length;

    const healthElement = document.getElementById(
        "system-health"
    );

    if (totalDevices === 0) {
        healthElement.textContent = "Unavailable";
        healthElement.className = "standby";

    } else if (failedDevices === totalDevices) {
        healthElement.textContent = "Critical";
        healthElement.className = "failed";

    } else if (availableDevices < totalDevices) {
        healthElement.textContent = "Degraded";
        healthElement.className = "overloaded";

    } else {
        healthElement.textContent = "Nominal";
        healthElement.className = "operational";
    }

    document.getElementById(
        "available-nodes"
    ).textContent = `${availableDevices} / ${totalDevices}`;

    document.getElementById(
        "failed-devices"
    ).textContent = failedDevices;

    document.getElementById(
        "active-sensors"
    ).textContent = `${activeSensors} / ${sensors.length}`;
}


// Sensor telemetry

function renderSensorTable() {
    const tableBody = document.getElementById(
        "sensor-table"
    );

    tableBody.replaceChildren();

    sensors.forEach(sensor => {
        const device = devices.find(
            item => item.deviceId === sensor.deviceId
        );

        const isStale =
            !device || device.state === "FAILED";

        const row = createElement("tr");

        const sensorValue = formatSensorValue(sensor);

        row.append(
            createElement(
                "td",
                "",
                sensor.individualName
            ),

            createElement(
                "td",
                "",
                sensor.deviceId
            ),

            createElement(
                "td",
                "",
                sensor.type
            ),

            createElement(
                "td",
                isStale ? "stale" : "",
                isStale
                    ? `${sensorValue} (stale)`
                    : sensorValue
            ),

            createElement(
                "td",
                "",
                formatTimestamp(
                    sensor.lastMeasurementTime
                )
            )
        );

        tableBody.appendChild(row);
    });
}


// Device inventory

function renderDeviceInventory() {
    const grid = document.getElementById("device-grid");

    grid.replaceChildren();

    devices.forEach(device => {
        const state = device.state.toLowerCase();

        const card = createElement(
            "article",
            "device-card"
        );

        const deviceSensors = sensors.filter(
            sensor => sensor.deviceId === device.deviceId
        );

        card.append(
            createElement("h3", "", device.deviceId),

            createElement("div", state, device.state),

            createMetric(
                "Battery level",
                device.batteryPercent,
                "battery-fill"
            ),

            createMetric(
                "CPU load",
                device.cpuLoad,
                "cpu-fill"
            ),

            createDetailRow(
                "Free memory",
                `${device.freeMemory} KB`
            ),

            createDetailRow(
                "Last heartbeat",
                formatTimestamp(device.lastHeartbeat)
            ),

            createDetailRow(
                "Connected sensors",
                deviceSensors.length
            )
        );

        deviceSensors.forEach(sensor => {
            const value = formatSensorValue(sensor);

            card.appendChild(
                createDetailRow(
                    sensor.type,
                    device.state === "FAILED"
                        ? `${value} (stale)`
                        : value
                )
            );
        });

        grid.appendChild(card);
    });
}

// Render complete interface

function renderInterface() {
    renderSummary();
    renderTopology();
    renderDeviceInspector();
    renderSensorTable();
    renderDeviceInventory();
}

// Temporary connection test



// Automatic data refresh

async function refreshData() {
    if (isRefreshing || isActionPending) {
        return;
    }

    isRefreshing = true;

    const connectionStatus = document.getElementById(
        "connection-status"
    );

    try {
        await loadSimulationData();

        renderInterface();

        connectionStatus.textContent = "Connected";
        connectionStatus.className = "operational";

        document.getElementById(
            "last-update"
        ).textContent =
            `Last update: ${formatTimestamp(new Date())}`;

    } catch (error) {
        console.error("Refresh failed:", error);

        connectionStatus.textContent = "Connection lost";
        connectionStatus.className = "failed";

    } finally {
        isRefreshing = false;
    }
}


// Simulation control

async function executeDeviceAction(action) {
    if (
        !selectedDeviceId ||
        isActionPending ||
        isRefreshing
    ) {
        return;
    }

    const deviceId = selectedDeviceId;

    isActionPending = true;

    renderDeviceInspector();

    try {
        await apiRequest(
            `/devices/${encodeURIComponent(deviceId)}/${action}`,
            {
                method: "POST"
            }
        );

    } catch (error) {
        console.error("Device action failed:", error);

        alert(
            `Unable to ${action} ${deviceId}: ${error.message}`
        );

    } finally {
        isActionPending = false;

        await refreshData();

        renderDeviceInspector();
    }
}


// Register simulation controls

function registerDeviceActions() {
    document.getElementById(
        "fail-button"
    ).addEventListener("click", () => {
        executeDeviceAction("fail");
    });

    document.getElementById(
        "recover-button"
    ).addEventListener("click", () => {
        executeDeviceAction("recover");
    });
}


// Application navigation

function registerNavigation() {
    const buttons = document.querySelectorAll(
        ".nav-button"
    );

    const pages = document.querySelectorAll(
        ".page"
    );

    buttons.forEach(button => {
        button.addEventListener("click", () => {
            const pageName = button.dataset.page;

            const targetPage = document.getElementById(
                `${pageName}-page`
            );

            if (!targetPage) {
                return;
            }

            pages.forEach(page => {
                page.hidden = true;
            });

            buttons.forEach(item => {
                item.classList.remove("active");
            });

            targetPage.hidden = false;

            button.classList.add("active");
        });
    });
}

// Initialize application

function initializeApplication() {
    registerNavigation();
    registerDeviceActions();

    refreshData();

    setInterval(
        refreshData,
        REFRESH_INTERVAL
    );
}

initializeApplication();
