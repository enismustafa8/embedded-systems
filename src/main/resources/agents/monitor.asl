// Initial goal
!check_device.

// Plan
+!check_device
    <- for (device_state(D, S) & battery_level(D, B) & cpu_load(D, C) & heartbeat_age(D, H)) {
        .print(D, " : ", S, " | Battery: ", B, " | CPU Load: ", C, " | Heartbeat age: ", H);

        if (H > 15 & not detected_failure(D)) {
            +detected_failure(D);
            .print(D, " failure detected");
            .send(allocator, tell, device_failure(D));
        };

        if (H <= 15 & detected_failure(D)) {
            -detected_failure(D);
            .print(D, " is recovered");
            .send(allocator, untell, device_failure(D));
        };

        if (B <= 20 & not low_battery(D)){
            +low_battery(D);
            .print(D, " is at: ", B, "%. Charge now!");
            .send(allocator, tell, low_battery(D));
        };

        if (B >= 25 & low_battery(D)){
            -low_battery(D);
            .print(D, " is good to go at: ", B);
            .send(allocator, untell, low_battery(D));
        }

        if (C >= 85 & not cpu_overload(D)){
            +cpu_overload(D);
            .print(D, " is at: ", C, "%. Too much overload");
            .send(allocator, tell, cpu_overload(D));
        };

        if (C <= 70 & cpu_overload(D)){
            -cpu_overload(D);
            .print(D, " is at:", C, " not too overloaded");
            .send(allocator, untell, cpu_overload(D));
        }
    };
    .wait(5000);
    !check_device.