plugins {
    id("kotlin-jvm-conventions")
}

dependencies {
    api(project(":core:common"))
    api(project(":core:habit"))
    api(project(":core:task"))
}
