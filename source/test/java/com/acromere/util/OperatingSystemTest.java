package com.acromere.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.sql.Array;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Fail.fail;

class OperatingSystemTest {

	private static final String MACOSX_USER_HOME = "/home/user";

	private static final String MACOSX_USER_DATA = MACOSX_USER_HOME + "/Library/Application Support";

	private static final String MACOSX_SHARED_DATA = "/Library/Application Support";

	private static final String UNIX_USER_HOME = "/home/user";

	private static final String UNIX_USER_DATA = UNIX_USER_HOME + "/.config";

	private static final String UNIX_SHARED_DATA = "/usr/local/share/data";

	private static final String WINDOWS_USER_HOME = "C:\\Users\\user";

	private static final String WINDOWS_USER_DATA = WINDOWS_USER_HOME + "\\AppData\\Roaming";

	private static final String WINDOWS_SHARED_DATA = "C:\\ProgramData";

	private static final String ARCH_X86 = "x86";

	private static final String ARCH_X64 = "x86_64";

	private static final String ARCH_ARM = "aarch64";

	static Stream<Arguments> getUserFolder() {
		return Stream.of(
			Arguments.of( "Windows 10", ARCH_X86, "10.0", WINDOWS_USER_HOME, WINDOWS_USER_DATA, WINDOWS_SHARED_DATA, OperatingSystem.UserFolder.DESKTOP, WINDOWS_USER_HOME + "/Desktop" ),
			Arguments.of( "Windows 10", ARCH_X86, "10.0", WINDOWS_USER_HOME, WINDOWS_USER_DATA, WINDOWS_SHARED_DATA, OperatingSystem.UserFolder.DOWNLOAD, WINDOWS_USER_HOME + "/Downloads" ),
			Arguments.of( "Windows 10", ARCH_X86, "10.0", WINDOWS_USER_HOME, WINDOWS_USER_DATA, WINDOWS_SHARED_DATA, OperatingSystem.UserFolder.DOCUMENTS, WINDOWS_USER_HOME + "/Documents" ),
			Arguments.of( "Windows 10", ARCH_X86, "10.0", WINDOWS_USER_HOME, WINDOWS_USER_DATA, WINDOWS_SHARED_DATA, OperatingSystem.UserFolder.MUSIC, WINDOWS_USER_HOME + "/Music" ),
			Arguments.of( "Windows 10", ARCH_X86, "10.0", WINDOWS_USER_HOME, WINDOWS_USER_DATA, WINDOWS_SHARED_DATA, OperatingSystem.UserFolder.PHOTOS, WINDOWS_USER_HOME + "/Pictures" ),
			Arguments.of( "Windows 10", ARCH_X86, "10.0", WINDOWS_USER_HOME, WINDOWS_USER_DATA, WINDOWS_SHARED_DATA, OperatingSystem.UserFolder.VIDEOS, WINDOWS_USER_HOME + "/Videos" ),
			Arguments.of( "Mac OS X", ARCH_X64, "14", MACOSX_USER_HOME, MACOSX_USER_DATA, MACOSX_SHARED_DATA, OperatingSystem.UserFolder.DESKTOP, MACOSX_USER_HOME + "/Desktop" ),
			Arguments.of( "Mac OS X", ARCH_X64, "14", MACOSX_USER_HOME, MACOSX_USER_DATA, MACOSX_SHARED_DATA, OperatingSystem.UserFolder.DOWNLOAD, MACOSX_USER_HOME + "/Downloads" ),
			Arguments.of( "Mac OS X", ARCH_X64, "14", MACOSX_USER_HOME, MACOSX_USER_DATA, MACOSX_SHARED_DATA, OperatingSystem.UserFolder.DOCUMENTS, MACOSX_USER_HOME + "/Documents" ),
			Arguments.of( "Mac OS X", ARCH_X64, "14", MACOSX_USER_HOME, MACOSX_USER_DATA, MACOSX_SHARED_DATA, OperatingSystem.UserFolder.MUSIC, MACOSX_USER_HOME + "/Music" ),
			Arguments.of( "Mac OS X", ARCH_X64, "14", MACOSX_USER_HOME, MACOSX_USER_DATA, MACOSX_SHARED_DATA, OperatingSystem.UserFolder.PHOTOS, MACOSX_USER_HOME + "/Pictures" ),
			Arguments.of( "Mac OS X", ARCH_X64, "14", MACOSX_USER_HOME, MACOSX_USER_DATA, MACOSX_SHARED_DATA, OperatingSystem.UserFolder.VIDEOS, MACOSX_USER_HOME + "/Videos" ),
			Arguments.of( "Linux", ARCH_X64, "2.6.32_45", UNIX_USER_HOME, UNIX_USER_DATA, UNIX_SHARED_DATA, OperatingSystem.UserFolder.DESKTOP, UNIX_USER_HOME + "/Desktop" ),
			Arguments.of( "Linux", ARCH_X64, "2.6.32_45", UNIX_USER_HOME, UNIX_USER_DATA, UNIX_SHARED_DATA, OperatingSystem.UserFolder.DOWNLOAD, UNIX_USER_HOME + "/Downloads" ),
			Arguments.of( "Linux", ARCH_X64, "2.6.32_45", UNIX_USER_HOME, UNIX_USER_DATA, UNIX_SHARED_DATA, OperatingSystem.UserFolder.DOCUMENTS, UNIX_USER_HOME + "/Documents" ),
			Arguments.of( "Linux", ARCH_X64, "2.6.32_45", UNIX_USER_HOME, UNIX_USER_DATA, UNIX_SHARED_DATA, OperatingSystem.UserFolder.MUSIC, UNIX_USER_HOME + "/Music" ),
			Arguments.of( "Linux", ARCH_X64, "2.6.32_45", UNIX_USER_HOME, UNIX_USER_DATA, UNIX_SHARED_DATA, OperatingSystem.UserFolder.PHOTOS, UNIX_USER_HOME + "/Pictures" ),
			Arguments.of( "Linux", ARCH_X64, "2.6.32_45", UNIX_USER_HOME, UNIX_USER_DATA, UNIX_SHARED_DATA, OperatingSystem.UserFolder.VIDEOS, UNIX_USER_HOME + "/Videos" )
		);
	}

	@BeforeEach
	void setup() {
		System.clearProperty( OperatingSystem.PROCESS_PRIVILEGE_KEY );
		System.clearProperty( OperatingSystem.CUSTOM_LAUNCHER_PATH );
		System.clearProperty( OperatingSystem.CUSTOM_LAUNCHER_NAME );
		System.clearProperty( OperatingSystem.JPACKAGE_APP_PATH );
	}

	@Test
	void testLinux() {
		OperatingSystem.reset();
		OperatingSystem.setName( "Linux" );
		OperatingSystem.setFamily( OperatingSystem.Family.LINUX );
		OperatingSystem.setArch( OperatingSystem.Arch.X64 );
		OperatingSystem.setVersion( "2.6.32_45" );
		OperatingSystem.setUserHomeFolder( Paths.get( UNIX_USER_HOME ) );
		OperatingSystem.setUserProgramDataFolder( Paths.get( UNIX_USER_DATA ) );
		OperatingSystem.setSharedProgramDataFolder( Paths.get( UNIX_SHARED_DATA ) );
		OperatingSystem.setDesktop( "KDE" );

		assertThat( OperatingSystem.isPosix() ).isTrue();
		assertThat( OperatingSystem.isLinux() ).isTrue();
		assertThat( OperatingSystem.isMac() ).isFalse();
		assertThat( OperatingSystem.isUnix() ).isTrue();
		assertThat( OperatingSystem.isWindows() ).isFalse();
		assertThat( OperatingSystem.getName() ).isEqualTo( "Linux" );
		assertThat( OperatingSystem.getFamily() ).isEqualTo( OperatingSystem.Family.LINUX );
		assertThat( OperatingSystem.getArch() ).isEqualTo( OperatingSystem.Arch.X64 );
		assertThat( OperatingSystem.getVersion() ).isEqualTo( "2.6.32_45" );
		assertThat( OperatingSystem.getJavaLauncherName() ).isEqualTo( "java" );
		assertThat( OperatingSystem.getProvider() ).isEqualTo( "Community" );
		assertThat( OperatingSystem.getExeSuffix() ).isEmpty();
		assertThat( OperatingSystem.getDesktop() ).isEqualTo( "KDE" );
	}

	@Test
	void testMac() {
		OperatingSystem.reset();
		OperatingSystem.setName( "Mac OS X" );
		OperatingSystem.setFamily( OperatingSystem.Family.MACOSX );
		OperatingSystem.setArch( OperatingSystem.Arch.PPC );
		OperatingSystem.setVersion( "10" );
		OperatingSystem.setUserHomeFolder( Paths.get( UNIX_USER_HOME ) );
		OperatingSystem.setUserProgramDataFolder( Paths.get( UNIX_USER_DATA ) );
		OperatingSystem.setSharedProgramDataFolder( Paths.get( UNIX_SHARED_DATA ) );
		OperatingSystem.setDesktop( "MAC" );

		assertThat( OperatingSystem.isPosix() ).isTrue();
		assertThat( OperatingSystem.isLinux() ).isFalse();
		assertThat( OperatingSystem.isMac() ).isTrue();
		assertThat( OperatingSystem.isUnix() ).isTrue();
		assertThat( OperatingSystem.isWindows() ).isFalse();
		assertThat( OperatingSystem.getName() ).isEqualTo( "Mac OS X" );
		assertThat( OperatingSystem.getFamily() ).isEqualTo( OperatingSystem.Family.MACOSX );
		assertThat( OperatingSystem.getArch() ).isEqualTo( OperatingSystem.Arch.PPC );
		assertThat( OperatingSystem.getVersion() ).isEqualTo( "10" );
		assertThat( OperatingSystem.getJavaLauncherName() ).isEqualTo( "java" );
		assertThat( OperatingSystem.getProvider() ).isEqualTo( "Apple" );
		assertThat( OperatingSystem.getExeSuffix() ).isEmpty();
		assertThat( OperatingSystem.getDesktop() ).isEqualTo( "MAC" );

		// Test the process launch workaround
		assertThat( System.getProperty( "jdk.lang.Process.launchMechanism" ) ).isEqualTo( "FORK" );
	}

	@Test
	void testWindows7() {
		OperatingSystem.reset();
		OperatingSystem.setName( "Windows 7" );
		OperatingSystem.setFamily( OperatingSystem.Family.WINDOWS );
		OperatingSystem.setArch( OperatingSystem.Arch.X86 );
		OperatingSystem.setVersion( "6.1" );
		OperatingSystem.setUserHomeFolder( Paths.get( WINDOWS_USER_HOME ) );
		OperatingSystem.setUserProgramDataFolder( Paths.get( WINDOWS_USER_DATA ) );
		OperatingSystem.setSharedProgramDataFolder( Paths.get( WINDOWS_SHARED_DATA ) );
		OperatingSystem.setDesktop( "WINDOWS" );

		assertThat( OperatingSystem.isPosix() ).isFalse();
		assertThat( OperatingSystem.isLinux() ).isFalse();
		assertThat( OperatingSystem.isMac() ).isFalse();
		assertThat( OperatingSystem.isUnix() ).isFalse();
		assertThat( OperatingSystem.isWindows() ).isTrue();
		assertThat( OperatingSystem.getName() ).isEqualTo( "Windows 7" );
		assertThat( OperatingSystem.getFamily() ).isEqualTo( OperatingSystem.Family.WINDOWS );
		assertThat( OperatingSystem.getArch() ).isEqualTo( OperatingSystem.Arch.X86 );
		assertThat( OperatingSystem.getVersion() ).isEqualTo( "6.1" );
		assertThat( OperatingSystem.getJavaLauncherName() ).isEqualTo( "javaw.exe" );
		assertThat( OperatingSystem.getProvider() ).isEqualTo( "Microsoft" );
		assertThat( OperatingSystem.getExeSuffix() ).isEqualTo( ".exe" );
		assertThat( OperatingSystem.getDesktop() ).isEqualTo( "WINDOWS" );
	}

	@Test
	void testWindows8() {
		OperatingSystem.setup( "Windows 8", ARCH_X86, "6.2", WINDOWS_USER_DATA, WINDOWS_SHARED_DATA );
		assertThat( OperatingSystem.isPosix() ).isFalse();
		assertThat( OperatingSystem.isLinux() ).isFalse();
		assertThat( OperatingSystem.isMac() ).isFalse();
		assertThat( OperatingSystem.isUnix() ).isFalse();
		assertThat( OperatingSystem.isWindows() ).isTrue();
		assertThat( OperatingSystem.getName() ).isEqualTo( "Windows 8" );
		assertThat( OperatingSystem.getFamily() ).isEqualTo( OperatingSystem.Family.WINDOWS );
		assertThat( OperatingSystem.getArch() ).isEqualTo( OperatingSystem.Arch.X86 );
		assertThat( OperatingSystem.getVersion() ).isEqualTo( "6.2" );
		assertThat( OperatingSystem.getJavaLauncherName() ).isEqualTo( "javaw.exe" );
		assertThat( OperatingSystem.getProvider() ).isEqualTo( "Microsoft" );
		assertThat( OperatingSystem.getExeSuffix() ).isEqualTo( ".exe" );
	}

	@Test
	void testWindows8_1() {
		OperatingSystem.setup( "Windows 8.1", ARCH_X86, "6.3", WINDOWS_USER_DATA, WINDOWS_SHARED_DATA );
		assertThat( OperatingSystem.isPosix() ).isFalse();
		assertThat( OperatingSystem.isLinux() ).isFalse();
		assertThat( OperatingSystem.isMac() ).isFalse();
		assertThat( OperatingSystem.isUnix() ).isFalse();
		assertThat( OperatingSystem.isWindows() ).isTrue();
		assertThat( OperatingSystem.getName() ).isEqualTo( "Windows 8.1" );
		assertThat( OperatingSystem.getFamily() ).isEqualTo( OperatingSystem.Family.WINDOWS );
		assertThat( OperatingSystem.getArch() ).isEqualTo( OperatingSystem.Arch.X86 );
		assertThat( OperatingSystem.getVersion() ).isEqualTo( "6.3" );
		assertThat( OperatingSystem.getJavaLauncherName() ).isEqualTo( "javaw.exe" );
		assertThat( OperatingSystem.getProvider() ).isEqualTo( "Microsoft" );
		assertThat( OperatingSystem.getExeSuffix() ).isEqualTo( ".exe" );
	}

	@Test
	void testWindows10() {
		OperatingSystem.setup( "Windows 10", ARCH_X86, "10.0", WINDOWS_USER_DATA, WINDOWS_SHARED_DATA );
		assertThat( OperatingSystem.isPosix() ).isFalse();
		assertThat( OperatingSystem.isLinux() ).isFalse();
		assertThat( OperatingSystem.isMac() ).isFalse();
		assertThat( OperatingSystem.isUnix() ).isFalse();
		assertThat( OperatingSystem.isWindows() ).isTrue();
		assertThat( OperatingSystem.getName() ).isEqualTo( "Windows 10" );
		assertThat( OperatingSystem.getFamily() ).isEqualTo( OperatingSystem.Family.WINDOWS );
		assertThat( OperatingSystem.getArch() ).isEqualTo( OperatingSystem.Arch.X86 );
		assertThat( OperatingSystem.getVersion() ).isEqualTo( "10.0" );
		assertThat( OperatingSystem.getJavaLauncherName() ).isEqualTo( "javaw.exe" );
		assertThat( OperatingSystem.getProvider() ).isEqualTo( "Microsoft" );
		assertThat( OperatingSystem.getExeSuffix() ).isEqualTo( ".exe" );
	}

	@Test
	void testWindows11() {
		OperatingSystem.setup( "Microsoft Windows 11 Pro", ARCH_X86, "10.0.22621", WINDOWS_USER_DATA, WINDOWS_SHARED_DATA );
		assertThat( OperatingSystem.isPosix() ).isFalse();
		assertThat( OperatingSystem.isLinux() ).isFalse();
		assertThat( OperatingSystem.isMac() ).isFalse();
		assertThat( OperatingSystem.isUnix() ).isFalse();
		assertThat( OperatingSystem.isWindows() ).isTrue();
		assertThat( OperatingSystem.getName() ).isEqualTo( "Microsoft Windows 11 Pro" );
		assertThat( OperatingSystem.getFamily() ).isEqualTo( OperatingSystem.Family.WINDOWS );
		assertThat( OperatingSystem.getArch() ).isEqualTo( OperatingSystem.Arch.X86 );
		assertThat( OperatingSystem.getVersion() ).isEqualTo( "10.0.22621" );
		assertThat( OperatingSystem.getJavaLauncherName() ).isEqualTo( "javaw.exe" );
		assertThat( OperatingSystem.getProvider() ).isEqualTo( "Microsoft" );
		assertThat( OperatingSystem.getExeSuffix() ).isEqualTo( ".exe" );
	}

	@Test
	void testIsProcessElevatedBecauseOfAdminUser() {
		OperatingSystem.reset();
		assertThat( OperatingSystem.isProcessElevated() ).isFalse();

		OperatingSystem.setAdminUser( true );
		assertThat( OperatingSystem.isProcessElevated() ).isTrue();
	}

	@Test
	void testIsProcessElevatedBecauseOfElevatedFlag() {
		OperatingSystem.reset();
		assertThat( OperatingSystem.isProcessElevated() ).isFalse();

		OperatingSystem.setElevatedProcess( true );
		assertThat( OperatingSystem.isProcessElevated() ).isTrue();
	}

	@Test
	void testDeriveProcessElevatedFlagMac() {
		OperatingSystem.setup( "Mac OS X", ARCH_ARM, "10", UNIX_USER_DATA, UNIX_SHARED_DATA );
		OperatingSystem.clearProcessElevatedFlag();
		System.setProperty( OperatingSystem.PROCESS_PRIVILEGE_KEY, OperatingSystem.NORMAL_PRIVILEGE_VALUE );
		assertThat( OperatingSystem.deriveProcessElevatedFlag() ).isFalse();

		OperatingSystem.clearProcessElevatedFlag();
		System.setProperty( OperatingSystem.PROCESS_PRIVILEGE_KEY, OperatingSystem.ELEVATED_PRIVILEGE_VALUE );
		assertThat( OperatingSystem.deriveProcessElevatedFlag() ).isTrue();
	}

	@Test
	void testDeriveProcessElevatedFlagUnix() {
		OperatingSystem.setup( "Linux", ARCH_X64, "2.6.32_45", UNIX_USER_DATA, UNIX_SHARED_DATA );
		OperatingSystem.clearProcessElevatedFlag();
		System.setProperty( OperatingSystem.PROCESS_PRIVILEGE_KEY, OperatingSystem.NORMAL_PRIVILEGE_VALUE );
		assertThat( OperatingSystem.deriveProcessElevatedFlag() ).isFalse();

		OperatingSystem.clearProcessElevatedFlag();
		System.setProperty( OperatingSystem.PROCESS_PRIVILEGE_KEY, OperatingSystem.ELEVATED_PRIVILEGE_VALUE );
		assertThat( OperatingSystem.deriveProcessElevatedFlag() ).isTrue();
	}

	@Test
	void testDeriveProcessElevatedFlagWindows() {
		OperatingSystem.setup( "Windows 7", ARCH_X86, "6.1", WINDOWS_USER_DATA, WINDOWS_SHARED_DATA );
		OperatingSystem.clearProcessElevatedFlag();
		assertThat( OperatingSystem.deriveProcessElevatedFlag() ).isFalse();

		System.setProperty( OperatingSystem.PROCESS_PRIVILEGE_KEY, OperatingSystem.ELEVATED_PRIVILEGE_VALUE );
		OperatingSystem.clearProcessElevatedFlag();
		assertThat( OperatingSystem.deriveProcessElevatedFlag() ).isTrue();
	}

	@Test
	void testElevateProcessMac() throws Exception {
		OperatingSystem.setup( "Mac OS X", ARCH_ARM, "10", UNIX_USER_DATA, UNIX_SHARED_DATA );

		String title = "Xenon";
		String program = "/Users/msoderquist@mastercontrol.com/Library/Application Support/Xenon/updates/Xenon.app";
		List<String> args = List.of( "--log-level", "debug" );

		List<String> parms = new ArrayList<>();
		parms.add( program );
		parms.addAll( args );
		ProcessBuilder builder = new ProcessBuilder( parms );

		OperatingSystem.elevateProcessBuilder( title, builder );

		String script = "do shell script \"open -a \\\"" + program + "\\\" --args " + String.join( " ", args ) + "\" with administrator privileges";
		assertThat( builder.command().get( 0 ) ).isEqualTo( "osascript" );
		assertThat( builder.command().get( 1 ) ).isEqualTo( "-e" );
		assertThat( builder.command().get( 2 ) ).isEqualTo( script );
		assertThat( builder.command() ).hasSize( 3 );
	}

	@Test
	void testElevateProcessUnix() throws Exception {
		OperatingSystem.setup( "Linux", ARCH_X64, "2.6.32_45", UNIX_USER_DATA, UNIX_SHARED_DATA );

		String program = "vi";
		ProcessBuilder builder = new ProcessBuilder( program );
		OperatingSystem.elevateProcessBuilder( program, builder );

		File pkexec = new File( "/usr/bin/pkexec" );
		File gksudo = new File( "/usr/bin/gksudo" );
		File kdesudo = new File( "/usr/bin/kdesudo" );
		if( pkexec.exists() ) {
			assertThat( builder.command().get( 0 ) ).isEqualTo( pkexec.toString() );
			assertThat( builder.command().get( 1 ) ).isEqualTo( program );
			assertThat( builder.command() ).hasSize( 2 );
		} else if( gksudo.exists() ) {
			assertThat( builder.command().get( 0 ) ).isEqualTo( gksudo.toString() );
			assertThat( builder.command().get( 1 ) ).isEqualTo( "-D" );
			assertThat( builder.command().get( 2 ) ).isEqualTo( program );
			assertThat( builder.command().get( 3 ) ).isEqualTo( "--" );
			assertThat( builder.command().get( 4 ) ).isEqualTo( program );
			assertThat( builder.command() ).hasSize( 5 );
		} else if( kdesudo.exists() ) {
			assertThat( builder.command().get( 0 ) ).isEqualTo( kdesudo.toString() );
			assertThat( builder.command().get( 2 ) ).isEqualTo( program );
			assertThat( builder.command() ).hasSize( 3 );
		} else {
			assertThat( builder.command().get( 0 ) ).isEqualTo( "xterm" );
			assertThat( builder.command().get( 1 ) ).isEqualTo( "-title" );
			assertThat( builder.command().get( 2 ) ).isEqualTo( program );
			assertThat( builder.command().get( 3 ) ).isEqualTo( "-e" );
			assertThat( builder.command().get( 4 ) ).isEqualTo( "sudo" );
			assertThat( builder.command().get( 5 ) ).isEqualTo( program );
			assertThat( builder.command() ).hasSize( 6 );
		}
	}

	@Test
	@SuppressWarnings( "ResultOfMethodCallIgnored" )
	void testElevateProcessWindows() throws Exception {
		OperatingSystem.setup( "Windows 7", ARCH_X86, "6.1", WINDOWS_USER_DATA, WINDOWS_SHARED_DATA );

		String program = "notepad.exe";
		ProcessBuilder builder = new ProcessBuilder( program );
		File elevate = new File( System.getProperty( "java.io.tmpdir" ), "elevate.js" );
		elevate.delete();

		OperatingSystem.elevateProcessBuilder( "Notepad", builder );

		int index = 0;
		assertThat( builder.command().get( index++ ) ).isEqualTo( "wscript" );
		assertThat( builder.command().get( index++ ) ).isEqualTo( elevate.getCanonicalPath() );
		assertThat( builder.command().get( index++ ) ).isEqualTo( program );
		assertThat( builder.command() ).hasSize( index );

		elevate.delete();
	}

	@Test
	void testReduceProcessMac() throws Exception {
		OperatingSystem.setup( "Mac OS X", ARCH_ARM, "10", UNIX_USER_DATA, UNIX_SHARED_DATA );
		System.setProperty( OperatingSystem.PROCESS_PRIVILEGE_KEY, OperatingSystem.ELEVATED_PRIVILEGE_VALUE );
		ProcessBuilder builder = new ProcessBuilder( "textmate" );

		OperatingSystem.reduceProcessBuilder( builder );

		int index = 0;
		assertThat( builder.command().get( index++ ) ).isEqualTo( "su" );
		assertThat( builder.command().get( index++ ) ).isEqualTo( "-" );
		assertThat( builder.command().get( index++ ) ).isEqualTo( System.getenv( "SUDO_USER" ) );
		assertThat( builder.command().get( index++ ) ).isEqualTo( "--" );
		assertThat( builder.command().get( index++ ) ).isEqualTo( "textmate" );
		assertThat( builder.command() ).hasSize( index );
	}

	@Test
	void testReduceProcessUnix() throws Exception {
		OperatingSystem.setup( "Linux", ARCH_X64, "2.6.32_45", UNIX_USER_DATA, UNIX_SHARED_DATA );
		System.setProperty( OperatingSystem.PROCESS_PRIVILEGE_KEY, OperatingSystem.ELEVATED_PRIVILEGE_VALUE );
		ProcessBuilder builder = new ProcessBuilder( "vi" );

		OperatingSystem.reduceProcessBuilder( builder );

		int index = 0;
		assertThat( builder.command().get( index++ ) ).isEqualTo( "su" );
		assertThat( builder.command().get( index++ ) ).isEqualTo( "-" );
		assertThat( builder.command().get( index++ ) ).isEqualTo( System.getenv( "SUDO_USER" ) );
		assertThat( builder.command().get( index++ ) ).isEqualTo( "--" );
		assertThat( builder.command().get( index++ ) ).isEqualTo( "vi" );
		assertThat( builder.command() ).hasSize( index );
	}

	@Test
	void testReduceProcessWindows() {
		OperatingSystem.setup( "Windows 7", ARCH_X86, "6.1", WINDOWS_USER_DATA, WINDOWS_SHARED_DATA );
		System.setProperty( OperatingSystem.PROCESS_PRIVILEGE_KEY, OperatingSystem.ELEVATED_PRIVILEGE_VALUE );
		ProcessBuilder builder = new ProcessBuilder( OperatingSystem.getJavaLauncherPath(), "-jar", "C:\\Program Files\\Escape\\program.jar", "-update", "false" );

		IOException exception = null;
		try {
			OperatingSystem.reduceProcessBuilder( builder );
			fail( "Launching a normal processes from an elevated processes in Windows is impossible." );
		} catch( IOException ioexception ) {
			exception = ioexception;
		}

		assertThat( exception ).isNotNull();
	}

	@Test
	void testGetJavaExecutablePath() {
		String java = OperatingSystem.isWindows() ? "javaw.exe" : "java";
		String javaPath = System.getProperty( "java.home" ) + File.separator + "bin" + File.separator + java;
		assertThat( OperatingSystem.getJavaLauncherPath() ).isEqualTo( javaPath );
	}

	@Test
	void testResolveNativeLibPath() {
		OperatingSystem.setup( "Windows 8", ARCH_X86, "6.2", WINDOWS_USER_DATA, WINDOWS_SHARED_DATA );
		assertThat( OperatingSystem.resolveNativeLibPath( "rxtxSerial" ) ).isEqualTo( "win/x86/rxtxSerial.dll" );

		OperatingSystem.setup( "Linux", ARCH_X64, "2.6.32_45", UNIX_USER_DATA, UNIX_SHARED_DATA );
		assertThat( OperatingSystem.resolveNativeLibPath( "rxtxSerial" ) ).isEqualTo( "linux/x86_64/librxtxSerial.so" );
	}

	@ParameterizedTest
	@MethodSource
	void getUserFolder( String family, String arch, String version, String userHome, String userData, String sharedData, OperatingSystem.UserFolder folder, String expected ) {
		OperatingSystem.setup( family, arch, version, userHome, userData, sharedData );
		assertThat( OperatingSystem.getUserFolder( folder ) ).isEqualTo( Paths.get( expected ) );
	}

	@Test
	void testGetUserProgramDataFolder() {
		OperatingSystem.setup( "Windows 10", ARCH_X86, "10.0", WINDOWS_USER_DATA, WINDOWS_SHARED_DATA );
		assertThat( OperatingSystem.getUserProgramDataFolder( "program", "Program" ) ).isEqualTo( Paths.get( WINDOWS_USER_DATA ).resolve( "Program" ) );

		OperatingSystem.setup( "Mac OS X", ARCH_X64, "14", MACOSX_USER_DATA, MACOSX_SHARED_DATA );
		assertThat( OperatingSystem.getUserProgramDataFolder( "program", "Program" ) ).isEqualTo( Paths.get( MACOSX_USER_DATA ).resolve( "Program" ) );

		OperatingSystem.setup( "Linux", ARCH_X64, "2.6.32_45", UNIX_USER_DATA, UNIX_SHARED_DATA );
		assertThat( OperatingSystem.getUserProgramDataFolder( "program", "Program" ) ).isEqualTo( Paths.get( UNIX_USER_DATA ).resolve( "program" ) );
	}

	@Test
	void testBaseGetUserProgramDataFolder() {
		OperatingSystem.setup( "Windows 10", ARCH_X86, "10.0", WINDOWS_USER_DATA, WINDOWS_SHARED_DATA );
		assertThat( OperatingSystem.getUserProgramDataFolder() ).isEqualTo( Paths.get( WINDOWS_USER_DATA ) );

		OperatingSystem.setup( "Mac OS X", ARCH_X64, "14", MACOSX_USER_DATA, MACOSX_SHARED_DATA );
		assertThat( OperatingSystem.getUserProgramDataFolder() ).isEqualTo( Paths.get( MACOSX_USER_DATA ) );

		OperatingSystem.setup( "Linux", ARCH_X64, "2.6.32_45", UNIX_USER_DATA, UNIX_SHARED_DATA );
		assertThat( OperatingSystem.getUserProgramDataFolder() ).isEqualTo( Paths.get( UNIX_USER_DATA ) );
	}

	@Test
	void testGetSharedProgramDataFolder() {
		OperatingSystem.setup( "Windows 10", ARCH_X86, "10.0", WINDOWS_USER_DATA, WINDOWS_SHARED_DATA );
		assertThat( OperatingSystem.getSharedProgramDataFolder( "program", "Program" ) ).isEqualTo( Paths.get( WINDOWS_SHARED_DATA ).resolve( "Program" ) );

		OperatingSystem.setup( "Mac OS X", ARCH_X64, "14", MACOSX_USER_DATA, MACOSX_SHARED_DATA );
		assertThat( OperatingSystem.getSharedProgramDataFolder( "program", "Program" ) ).isEqualTo( Paths.get( MACOSX_SHARED_DATA ).resolve( "Program" ) );

		OperatingSystem.setup( "Linux", ARCH_X64, "2.6.32_45", UNIX_USER_DATA, UNIX_SHARED_DATA );
		assertThat( OperatingSystem.getSharedProgramDataFolder( "program", "Program" ) ).isEqualTo( Paths.get( UNIX_SHARED_DATA ).resolve( "program" ) );
	}

	@Test
	void testGetBaseSharedProgramDataFolder() {
		OperatingSystem.setup( "Windows 10", ARCH_X86, "10.0", WINDOWS_USER_DATA, WINDOWS_SHARED_DATA );
		assertThat( OperatingSystem.getSharedProgramDataFolder() ).isEqualTo( Paths.get( WINDOWS_SHARED_DATA ) );

		OperatingSystem.setup( "Mac OS X", ARCH_X64, "14", MACOSX_USER_DATA, MACOSX_SHARED_DATA );
		assertThat( OperatingSystem.getSharedProgramDataFolder() ).isEqualTo( Paths.get( MACOSX_SHARED_DATA ) );

		OperatingSystem.setup( "Linux", ARCH_X64, "2.6.32_45", UNIX_USER_DATA, UNIX_SHARED_DATA );
		assertThat( OperatingSystem.getSharedProgramDataFolder() ).isEqualTo( Paths.get( UNIX_SHARED_DATA ) );
	}

	@Test
	void testGetJavaLauncherName() {
		OperatingSystem.setup( "Linux", ARCH_X64, "2.6.32_45", UNIX_USER_DATA, UNIX_SHARED_DATA );
		assertThat( OperatingSystem.getJavaLauncherName() ).isEqualTo( OperatingSystem.isWindows() ? "javaw.exe" : "java" );

		System.setProperty( OperatingSystem.CUSTOM_LAUNCHER_NAME, "Mock" );
		assertThat( OperatingSystem.getJavaLauncherName() ).isEqualTo( "Mock" );
	}

	@Test
	void testGetJavaLauncherPath() {
		OperatingSystem.setup( "Linux", ARCH_X64, "2.6.32_45", UNIX_USER_DATA, UNIX_SHARED_DATA );
		assertThat( OperatingSystem.getJavaLauncherPath() ).isEqualTo( System.getProperty( "java.home" ) + File.separator + "bin" + File.separator + OperatingSystem.getJavaLauncherName() );

		System.setProperty( OperatingSystem.CUSTOM_LAUNCHER_PATH, "/this/is/the/launcher/path" );
		System.setProperty( OperatingSystem.CUSTOM_LAUNCHER_NAME, "Mock" );
		assertThat( OperatingSystem.getJavaLauncherPath() ).isEqualTo( "/this/is/the/launcher/path" + File.separator + "Mock" );
	}

	@Test
	void testGetJavaLauncherNameWithJPackageAppPath() {
		OperatingSystem.setup( "Linux", ARCH_X64, "2.6.32_45", UNIX_USER_DATA, UNIX_SHARED_DATA );
		assertThat( OperatingSystem.getJavaLauncherName() ).isEqualTo( OperatingSystem.isWindows() ? "javaw.exe" : "java" );

		System.setProperty( OperatingSystem.JPACKAGE_APP_PATH, "/this/is/the/launcher/path/Mock" );
		assertThat( OperatingSystem.getJavaLauncherName() ).isEqualTo( "Mock" );
	}

	@Test
	void testGetJavaLauncherPathWithJPackageAppPath() {
		OperatingSystem.setup( "Linux", ARCH_X64, "2.6.32_45", UNIX_USER_DATA, UNIX_SHARED_DATA );
		assertThat( OperatingSystem.getJavaLauncherPath() ).isEqualTo( System.getProperty( "java.home" ) + File.separator + "bin" + File.separator + OperatingSystem.getJavaLauncherName() );

		System.setProperty( OperatingSystem.JPACKAGE_APP_PATH, "/this/is/the/launcher/path/Mock" );
		assertThat( OperatingSystem.getJavaLauncherPath() ).isEqualTo( "/this/is/the/launcher/path/Mock" );
	}

	@Test
	void testGetJavaLauncherNameWithWindowsPath() {
		OperatingSystem.setup( "Windows 10", ARCH_X86, "10.0", WINDOWS_USER_DATA, WINDOWS_SHARED_DATA );
		assertThat( OperatingSystem.getJavaLauncherName() ).isEqualTo( OperatingSystem.isWindows() ? "javaw.exe" : "java" );

		String launcherPath = "C:\\Program Files\\Mock\\Mock.exe";
		System.setProperty( OperatingSystem.JPACKAGE_APP_PATH, launcherPath );
		assertThat( OperatingSystem.getJavaLauncherName() ).isEqualTo( "Mock.exe" );
	}

	@Test
	void testGetJavaLauncherPathWithWindowsPath() {
		OperatingSystem.setup( "Windows 10", ARCH_X86, "10.0", WINDOWS_USER_DATA, WINDOWS_SHARED_DATA );
		assertThat( OperatingSystem.getJavaLauncherName() ).isEqualTo( OperatingSystem.isWindows() ? "javaw.exe" : "java" );

		String launcherPath = "C:\\Program Files\\Mock\\Mock.exe";
		System.setProperty( OperatingSystem.JPACKAGE_APP_PATH, launcherPath );
		assertThat( OperatingSystem.getJavaLauncherPath() ).isEqualTo( "C:\\Program Files\\Mock\\Mock.exe" );
	}

}
