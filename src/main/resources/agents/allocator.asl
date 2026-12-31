!initialize.

+!initialize
    <- .print("Task Allocation Agent initialized").

//Trigger
+device_failure(D)[source(monitor)]
    <- .print("Task Allocation Agent received failure notification for: ", D).

-device_failure(D)[source(monitor)]
    <- .print(D, " is running ok now").

+low_battery(D)[source(monitor)]
    <- .print("Task Allocation Agent received low battery notification for: ", D).

-low_battery(D)[source(monitor)]
    <- .print("Task Allocation Agent received good battery notification for: ", D).

+cpu_overload(D)[source(monitor)]
    <- .print("Task Allocation Agent received cpu overload notification for: ", D).

-cpu_overload(D)[source(monitor)]
    <- .print("Task Allocation Agent received good cpu load notification for: ", D).