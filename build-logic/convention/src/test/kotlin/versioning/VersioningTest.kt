package versioning

import org.amshove.kluent.shouldBeEqualTo
import org.gradle.api.GradleException
import org.gradle.testfixtures.ProjectBuilder
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir
import java.io.File

class VersioningTest {

    @TempDir
    lateinit var rootDir: File

    private lateinit var sut: Versioning

    @BeforeEach
    fun setUp() {
        sut = Versioning(rootDir)
        sut.versionFile.parentFile.mkdirs()
        sut.versionFile.writeText(VALID_CONTENT)
    }

    @Test
    fun `should read the same version from the file and the project`() {
        val expected = Versioning.Version("1.3.0.2", versionCode = 1030002, major = 1, minor = 3, patch = 0, build = 2)

        sut.readVersion() shouldBeEqualTo expected
        readAppVersion() shouldBeEqualTo expected
    }

    @Test
    fun `should write the new version name and code`() {
        sut.setVersion(major = 1, minor = 4, patch = 0, build = 1)

        sut.readVersion() shouldBeEqualTo
            Versioning.Version("1.4.0.1", versionCode = 1040001, major = 1, minor = 4, patch = 0, build = 1)
    }

    @Test
    fun `should fail when the version file is missing`() {
        sut.versionFile.delete()

        assertReadFails("release/version.properties does not exist!")
    }

    @Test
    fun `should fail when a value is missing`() {
        sut.versionFile.writeText(VALID_CONTENT.replace("MAJOR=1", ""))

        assertReadFails("release/version.properties has no MAJOR value!")
    }

    @Test
    fun `should fail when a value is not a number`() {
        sut.versionFile.writeText(VALID_CONTENT.replace("MAJOR=1", "MAJOR=abc"))

        assertReadFails("release/version.properties has an invalid MAJOR value: abc")
    }

    private fun assertReadFails(message: String) {
        assertThrows<GradleException> { sut.readVersion() }.message shouldBeEqualTo message
        assertThrows<GradleException> { readAppVersion() }.message shouldBeEqualTo message
    }

    private fun readAppVersion() = ProjectBuilder.builder().withProjectDir(rootDir).build().readAppVersion()

    private companion object {
        const val VALID_CONTENT = "MAJOR=1\nMINOR=3\nPATCH=0\nBUILD=2\nVERSION_NAME=1.3.0.2\nVERSION_CODE=1030002\n"
    }
}
