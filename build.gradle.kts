plugins {
    kotlin("multiplatform") version "2.3.0" apply false
    kotlin("jvm") version "2.3.0" apply false
    kotlin("plugin.serialization") version "2.3.0" apply false
    id("com.android.library") version "9.0.0" apply false
}

allprojects {
    group = "com.hordeslop.wildcards"
    version = "0.1.0"
}
