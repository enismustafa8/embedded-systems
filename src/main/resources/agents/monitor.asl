//Belief / statement
device_state(operational).

//Initial goal
!check_device.

//Plan
+!check_device : device_state(operational) & battery_level(B)
    <- .print("Device is operational. Battery Level: ", B).

+!check_device : device_state(failed)
    <- .print("Device is failed").