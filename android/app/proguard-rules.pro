# The port's Java helpers are called from native code by name (platform/os/android_install.cpp, android_restart.cpp).
-keep class net.pokemonxdpc.port.** { *; }
