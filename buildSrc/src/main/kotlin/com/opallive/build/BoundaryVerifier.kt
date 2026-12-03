package com.opallive.build

import java.io.File
import java.util.zip.ZipFile
import javax.xml.parsers.DocumentBuilderFactory

/**
 * Enforces OpalLive's five-module acyclic architecture and prohibited streaming/camera exclusions.
 */
object BoundaryVerifier {

    private val allowedProjectEdges: Map<String, Set<String>> = mapOf(
        ":app" to setOf(":core:designsystem", ":core:navigation", ":core:telemetry", ":core:model"),
        ":core:designsystem" to emptySet(),
        ":core:navigation" to emptySet(),
        ":core:telemetry" to emptySet(),
        ":core:model" to emptySet(),
    )

    private val prohibitedGroups = setOf(
        "com.github.pedroSG94.RootEncoder",
        "androidx.camera",
    )

    private val prohibitedPackagePrefixes = listOf(
        "com.pedro.",
        "androidx.camera.",
        "android.hardware.camera2.",
    )

    private val prohibitedClassPrefixes = listOf(
        "com/pedro/",
        "androidx/camera/",
        "android/hardware/camera2/",
    )

    private val protocolSegments = setOf("rtmp", "srt", "whip")

    private val prohibitedPermissions = setOf(
        "android.permission.CAMERA",
        "android.permission.RECORD_AUDIO",
    )

    fun verifyProjectEdges(modulePath: String, projectDeps: Set<String>): List<String> {
        val allowed = allowedProjectEdges[modulePath]
            ?: return listOf("Unknown production module '$modulePath' is not in the approved 5-module set.")
        val violations = mutableListOf<String>()
        for (dep in projectDeps.sorted()) {
            if (dep !in allowed) {
                violations += "Forbidden project edge: '$modulePath' -> '$dep' (allowed: $allowed)"
            }
        }
        return violations
    }

    fun checkCoordinate(group: String, artifact: String): String? {
        if (group in prohibitedGroups) {
            return "Prohibited dependency group '$group:$artifact'"
        }
        val groupSegs = group.lowercase().split('.', '_', '-')
        val artSegs = artifact.lowercase().split('.', '_', '-')
        val matched = (groupSegs + artSegs).firstOrNull { it in protocolSegments }
        if (matched != null) {
            return "Prohibited protocol coordinate segment '$matched' in '$group:$artifact'"
        }
        return null
    }

    fun checkArtifactArchive(file: File): List<String> {
        if (!file.exists() || !file.isFile) {
            throw IllegalStateException("Resolved artifact file does not exist or is not a regular file: ${file.absolutePath}")
        }
        val ext = file.extension.lowercase()
        if (ext != "jar" && ext != "aar") return emptyList()
        val violations = mutableListOf<String>()
        ZipFile(file).use { zip ->
            val entries = zip.entries()
            while (entries.hasMoreElements()) {
                val entry = entries.nextElement()
                val name = entry.name
                if (name.endsWith(".class")) {
                    val matchedPrefix = prohibitedClassPrefixes.firstOrNull { name.startsWith(it) }
                    if (matchedPrefix != null) {
                        violations += "Prohibited class '$name' inside '${file.name}' (matched '$matchedPrefix')"
                        break
                    }
                } else if (ext == "aar" && (name == "classes.jar" || (name.startsWith("libs/") && name.endsWith(".jar")))) {
                    val temp = File.createTempFile("nested-", ".jar")
                    try {
                        zip.getInputStream(entry).use { input ->
                            temp.outputStream().use { output -> input.copyTo(output) }
                        }
                        violations += checkArtifactArchive(temp).map { "$it (nested in ${file.name}:$name)" }
                    } finally {
                        temp.delete()
                    }
                }
            }
        }
        return violations
    }

    fun checkManifestXml(manifestFile: File): List<String> {
        if (!manifestFile.exists()) return emptyList()
        val violations = mutableListOf<String>()
        val factory = DocumentBuilderFactory.newInstance().apply { isNamespaceAware = true }
        val doc = factory.newDocumentBuilder().parse(manifestFile)
        val permissionTags = listOf("uses-permission", "uses-permission-sdk-23")
        for (tag in permissionTags) {
            val usesPerms = doc.getElementsByTagName(tag)
            for (i in 0 until usesPerms.length) {
                val node = usesPerms.item(i)
                val attrs = node.attributes ?: continue
                val nameAttr = attrs.getNamedItemNS("http://schemas.android.com/apk/res/android", "name")
                    ?: attrs.getNamedItem("android:name")
                val perm = nameAttr?.nodeValue ?: continue
                if (perm in prohibitedPermissions) {
                    violations += "Prohibited manifest permission '$perm' in <$tag> of '${manifestFile.name}'"
                }
            }
        }
        return violations
    }

    /**
     * Deterministic Kotlin lexical scanner: strips comments and string/char literals,
     * then inspects package declarations, import directives, and dotted qualified names.
     * Fails closed on production .java files.
     */
    fun checkSourceFile(file: File, sourceText: String): List<String> {
        if (file.extension.equals("java", ignoreCase = true)) {
            return listOf("Production Java file '${file.name}' is not permitted without an equivalent Java lexical scanner.")
        }
        if (!file.extension.equals("kt", ignoreCase = true)) return emptyList()

        val tokens = tokenizeKotlinCode(sourceText)
        val violations = mutableListOf<String>()

        var i = 0
        while (i < tokens.size) {
            val tok = tokens[i]
            if (tok == "package" || tok == "import") {
                val segs = mutableListOf<String>()
                var j = i + 1
                while (j < tokens.size) {
                    val t = tokens[j]
                    if (t == ".") {
                        j++
                        continue
                    }
                    if (isIdentOrWildcard(t)) {
                        segs += t
                        j++
                        if (j < tokens.size && tokens[j] == ".") continue else break
                    } else {
                        break
                    }
                }
                checkQualifiedName(segs.joinToString("."), file.name)?.let { violations += it }
                i = j
                continue
            }
            if (isIdent(tok) && i + 2 < tokens.size && tokens[i + 1] == ".") {
                val segs = mutableListOf(tok)
                var j = i + 1
                while (j + 1 < tokens.size && tokens[j] == "." && isIdent(tokens[j + 1])) {
                    segs += tokens[j + 1]
                    j += 2
                }
                if (segs.size >= 2) {
                    checkQualifiedName(segs.joinToString("."), file.name)?.let { violations += it }
                    i = j
                    continue
                }
            }
            i++
        }
        return violations.distinct()
    }

    private fun checkQualifiedName(fqn: String, fileName: String): String? {
        val prefix = prohibitedPackagePrefixes.firstOrNull { fqn.startsWith(it) || "$fqn.".startsWith(it) }
        if (prefix != null) {
            return "Prohibited qualified reference '$fqn' in '$fileName' (matched '$prefix')"
        }
        val segments = fqn.split('.')
        val protoSeg = segments.dropLast(1).firstOrNull { it.lowercase() in protocolSegments }
            ?: segments.firstOrNull { it.lowercase() in protocolSegments && segments.size >= 2 }
        if (protoSeg != null) {
            return "Prohibited protocol package segment '$protoSeg' in '$fqn' ($fileName)"
        }
        return null
    }

    private fun isIdent(s: String): Boolean = s.isNotEmpty() && (s[0].isLetter() || s[0] == '_' || s[0] == '`')
    private fun isIdentOrWildcard(s: String): Boolean = s == "*" || isIdent(s)

    private fun tokenizeKotlinCode(src: String): List<String> {
        val tokens = mutableListOf<String>()
        var i = 0
        val n = src.length
        while (i < n) {
            val c = src[i]
            // Line comment
            if (c == '/' && i + 1 < n && src[i + 1] == '/') {
                i += 2
                while (i < n && src[i] != '\n') i++
                continue
            }
            // Block / KDoc comment (nested supported)
            if (c == '/' && i + 1 < n && src[i + 1] == '*') {
                var depth = 1
                i += 2
                while (i < n && depth > 0) {
                    if (src[i] == '/' && i + 1 < n && src[i + 1] == '*') {
                        depth++; i += 2
                    } else if (src[i] == '*' && i + 1 < n && src[i + 1] == '/') {
                        depth--; i += 2
                    } else {
                        i++
                    }
                }
                continue
            }
            // Triple-quoted string
            if (c == '"' && i + 2 < n && src[i + 1] == '"' && src[i + 2] == '"') {
                i += 3
                while (i < n) {
                    if (src[i] == '"' && i + 2 < n && src[i + 1] == '"' && src[i + 2] == '"') {
                        i += 3
                        break
                    }
                    i++
                }
                continue
            }
            // Normal string literal
            if (c == '"') {
                i++
                while (i < n) {
                    if (src[i] == '\\') { i += 2; continue }
                    if (src[i] == '"') { i++; break }
                    i++
                }
                continue
            }
            // Char literal
            if (c == '\'') {
                i++
                while (i < n) {
                    if (src[i] == '\\') { i += 2; continue }
                    if (src[i] == '\'') { i++; break }
                    i++
                }
                continue
            }
            // Backtick identifier
            if (c == '`') {
                val start = i
                i++
                while (i < n && src[i] != '`') i++
                if (i < n) i++
                tokens += src.substring(start, i)
                continue
            }
            if (c.isLetter() || c == '_') {
                val start = i
                i++
                while (i < n && (src[i].isLetterOrDigit() || src[i] == '_')) i++
                tokens += src.substring(start, i)
                continue
            }
            if (c == '.' || c == '*') {
                tokens += c.toString()
            }
            i++
        }
        return tokens
    }
}
