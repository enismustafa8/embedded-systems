// Initial goal
!check_device.

// Plan
+!check_device
    <- for (device_state(D, S) & battery_level(D, B) & cpu_load(D, C) & heartbeat_age(D, H)) {
        .print(D, " : ", S, " | Battery: ", B, " | CPU Load: ", C, " | Heartbeat age: ", H);

        if (H > 15 & not detected_failure(D)) {
            +detected_failure(D);
            .print(D, " failure detected");
        };

        if (H <= 15 & detected_failure(D)) {
            -detected_failure(D);
            .print(D, " is recovered");
        };

        if (B <= 20 & not low_battery(D)){
            +low_battery(D);
            .print(D, "is at: ", B, "%. Charge now!");
        };

        if (B >= 25 & low_battery(D)){
            -low_battery(D);
            .print(D, "is good to go at: ", B);
        }
    };
    .wait(5000);
    !check_device.