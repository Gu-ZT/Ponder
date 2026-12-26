plugins {
    id("net.neoforged.moddev")
}

neoForge {
    version = "neo_version"()
    accessTransformers.from("src/main/resources/META-INF/accesstransformer.cfg")
}

dependencies {
    compileOnly("dev.engine-room.flywheel:flywheel-neoforge:${"flywheel_version"()}")
}

configurations {
    create("commonJava") {
        isCanBeResolved = false
        isCanBeConsumed = true
    }
    create("commonResources") {
        isCanBeResolved = false
        isCanBeConsumed = true
    }
}

artifacts {
    add("commonJava", sourceSets["main"].java.sourceDirectories.singleFile)
    add("commonResources", sourceSets["main"].resources.sourceDirectories.singleFile)
}

operator fun String.invoke(): String {
    return rootProject.ext[this] as? String
        ?: throw IllegalStateException("Property $this is not defined")
}
