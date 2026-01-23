package com.example

import groovy.json.JsonOutput
import org.apache.commons.io.FileUtils
import org.apache.logging.log4j.LogManager

class App {
    static void main(String[] args) {
        def log = LogManager.getLogger(App)

        def payload = [
            app: "groovy-sbom-lab",
            time: new Date().toString(),
            args: args
        ]

        def json = JsonOutput.prettyPrint(JsonOutput.toJson(payload))
        def outFile = new File("build/output.json")
        FileUtils.forceMkdirParent(outFile)
        FileUtils.writeStringToFile(outFile, json, "UTF-8")

        log.info("Wrote {}", outFile.absolutePath)
        println json
    }
}
