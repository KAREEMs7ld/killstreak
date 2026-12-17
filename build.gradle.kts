plugins { java }
repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://repo.extendedclip.com/releases/")
}
dependencies {
    compileOnly("io.papermc.paper:paper-api:26.3.build.237-stable")
    compileOnly("me.clip:placeholderapi:2.11.6")
}
java { toolchain.languageVersion.set(JavaLanguageVersion.of(25)) }
