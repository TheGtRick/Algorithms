# Campus WiFi Load Balancing (General GMPL Model)
# - Assign each entity (device/student) to exactly one WiFi
# - Only within radius (they can overlap)
# - Respect capacity
# - Minimize maximum normalized load mm
# - It allows entities to be UNCONNECTED if no WiFi in radius
# Command:
# glpsol --model wifi_load.mod --data case1.dat

set E;   # entities
set W;   # wifi points

param x{E};
param y{E};
param z{E};
param l{E} >= 0;

param xw{W};
param yw{W};
param zw{W};

param r{W} >= 0;   # radius
param s{W} >  0;   # speed (must be >0)
param c{W} >= 0;   # capacity

# penalty for leaving someone unconnected (big number)
param penalty >= 0 default 1000;

var a{E,W} binary;     # assignment
var unconn{E} binary;  # 1 if entity is not connected
var mm >= 0;           # max normalized load

# Objective: minimize max load + penalty for unconnected
minimize total_cost: mm + penalty * sum{e in E} unconn[e];

# Each entity either connects to exactly one WiFi OR is unconnected
s.t. assign_one{e in E}:
    sum{w in W} a[e,w] + unconn[e] = 1;

# Max load bound (normalized by speed)
s.t. load_bound{w in W}:
    (sum{e in E} a[e,w] * l[e]) / s[w] <= mm;

# Capacity limit (normalized by speed)
s.t. capacity{w in W}:
    (sum{e in E} a[e,w] * l[e]) / s[w] <= c[w];

# Radius constraint (squared distance)
s.t. within_radius{e in E, w in W}:
    a[e,w] * (
        (xw[w] - x[e])*(xw[w] - x[e]) +
        (yw[w] - y[e])*(yw[w] - y[e]) +
        (zw[w] - z[e])*(zw[w] - z[e])
    ) <= r[w]*r[w];

solve;

# Write solution to the file

printf "MM %g\n", mm > "output.txt";
printf "PENALTY %g\n", penalty >> "output.txt";

for {w in W} {
    printf "WIFI %s LOAD %g\n", w,
        (sum{e in E} a[e,w]*l[e]) / s[w] >> "output.txt";
}

for {e in E, w in W: a[e,w] > 0.5} {
    printf "ASSIGN %s %s\n", e, w >> "output.txt";
}

for {e in E: unconn[e] > 0.5} {
    printf "UNCONN %s\n", e >> "output.txt";
}

end;
