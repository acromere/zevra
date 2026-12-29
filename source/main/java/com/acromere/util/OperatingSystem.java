package com.acromere.util;

import lombok.CustomLog;
import lombok.Getter;
import lombok.Setter;

import java.io.*;
import java.lang.management.ManagementFactory;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

/**
 * A class to determine information about the operating system, such as
 * its family, architecture, version, and user folders, as well as to
 * start processes with elevated or reduced privileges.
 *
 * <p>
 * The operating system information is derived from system properties
 * when the class is loaded, and can be re-derived by calling
 * {@link #reset()}.
 * </p>
 */
@CustomLog
public class OperatingSystem {

	/**
	 * The name of the system property that sets the root of the Java launcher.
	 */
	public static final String CUSTOM_JPACKAGE_ROOT = "java.launcher.root";

	/**
	 * The name of the system property that overrides the Java launcher name.
	 */
	public static final String CUSTOM_LAUNCHER_NAME = "java.launcher.name";

	/**
	 * The name of the system property that sets the path of the Java launcher.
	 */
	public static final String CUSTOM_LAUNCHER_PATH = "java.launcher.path";

	/**
	 * The name of the system property that sets the path of the JPackage application.
	 * Yes, Java named the launcher property "jpackage.app-path".
	 */
	public static final String JPACKAGE_APP_PATH = "jpackage.app-path";

	static final String PROCESS_PRIVILEGE_KEY = OperatingSystem.class.getName() + ":process-privilege-key";

	static final String NORMAL_PRIVILEGE_VALUE = OperatingSystem.class.getName() + ":process-privilege-normal";

	static final String ELEVATED_PRIVILEGE_VALUE = OperatingSystem.class.getName() + ":process-privilege-elevated";

	private static final Map<UserFolder, Path> userFolderCache = new EnumMap<>( UserFolder.class );

	@Getter
	@Setter
	private static String name;

	@Getter
	@Setter
	private static Arch arch;

	@Getter
	@Setter
	private static Family family;

	@Getter
	@Setter
	private static String version;

	@Getter
	@Setter
	private static String desktop;

	@Getter
	@Setter
	private static boolean adminUser;

	@Getter
	@Setter
	private static boolean elevatedProcess;

	@Getter
	@Setter
	private static boolean fileSystemCaseSensitive;

	@Getter
	@Setter
	private static Path userHomeFolder;

	/**
	 * The program data folder for the operating system. On Windows systems
	 * this is the %APPDATA% location. On other systems this is $HOME.
	 * <p>
	 * Examples:
	 * <p>
	 * Windows 7: C:\Users\&lt;username&gt;\AppData\Roaming
	 * <br/> Linux: /home/&lt;username&gt;
	 */
	@Getter
	@Setter
	private static Path userProgramDataFolder;

	/**
	 * The shared program data folder for the operating system. On Windows
	 * systems this is the %ALLUSERSPROFILE% location. On Linux systems this is
	 * /usr/local/share/data.
	 * <p>
	 * Examples:
	 * <p>
	 * Windows 7: C:/ProgramData/<br/> Linux: /usr/local/share/data/
	 */
	@Getter
	@Setter
	private static Path sharedProgramDataFolder;

	static {
		reset();
	}

	/**
	 * Get a summary of the known operating system properties as
	 * <code>key=value</code> pairs.
	 *
	 * @return A summary string of the known properties
	 */
	public static String info() {
		StringBuilder builder = new StringBuilder();
		if( name != null ) builder.append( "name=" ).append( name );
		if( version != null ) builder.append( "version=" ).append( version );
		if( userHomeFolder != null ) builder.append( "userHome=" ).append( userHomeFolder );
		if( userProgramDataFolder != null ) builder.append( "userData=" ).append( userProgramDataFolder );
		if( sharedProgramDataFolder != null ) builder.append( "sharedData=" ).append( sharedProgramDataFolder );
		if( desktop != null ) builder.append( "desktop=" ).append( desktop );
		return builder.toString();
	}

	/**
	 * Re-derive all operating system state from the system properties.
	 *
	 * <p>
	 * This method also sets the <code>jdk.lang.Process.launchMechanism</code>
	 * system property to <code>FORK</code>.
	 * </p>
	 */
	public static void reset() {
		userFolderCache.clear();

		// Set the OS name
		name = System.getProperty( "os.name" );

		// Determine the OS family
		family = parseFamily( System.getProperty( "os.name" ) );

		// Determine the OS architecture
		arch = parseArch( System.getProperty( "os.arch" ) );

		// Store the OS version
		version = deriveVersion( family, System.getProperty( "os.version" ) );

		// Case-sensitive file system
		fileSystemCaseSensitive = deriveFileSystemCaseInsensitive();

		// User home folder
		userHomeFolder = deriveUserHomeFolder( System.getProperty( "user.home" ) );

		// User program data folder
		userProgramDataFolder = deriveUserDataFolder( family );

		// Shared program data folder
		sharedProgramDataFolder = deriveProgramDataFolder( family );

		desktop = deriveDesktop( family );

		adminUser = deriveAdminUser();

		elevatedProcess = deriveProcessElevatedFlag();

		// Execution workaround
		System.setProperty( "jdk.lang.Process.launchMechanism", "FORK" );
	}

	static void setup( String name, String arch, String version, String userData, String sharedData ) {
		setup( name, arch, version, null, userData, sharedData );
	}

	static void setup( String name, String arch, String version, String userHome, String userData, String sharedData ) {
		setup( name, arch, version, userHome, userData, sharedData, null );
	}

	/**
	 * The init() method is intentionally package private, and separate from the
	 * static initializer, so the initialization logic can be tested.
	 *
	 * @param name The os name from System.getProperty("os.name")
	 * @param arch The os arch from System.getProperty("os.arch")
	 * @param version The os version from System.getProperty("os.version")
	 * @param userHome The user home folder from System.getProperty("user.home")
	 * @param userData The program user data folder
	 * @param sharedData The program shared data folder
	 * @param desktop The desktop environment
	 */
	static void setup( String name, String arch, String version, String userHome, String userData, String sharedData, String desktop ) {
		userFolderCache.clear();
		setName( name );
		setArch( parseArch( arch ) );
		setFamily( parseFamily( name ) );
		setVersion( version );
		setUserHomeFolder( userHome == null ? deriveUserHomeFolder( System.getProperty( "user.home" ) ) : Paths.get( userHome ) );
		setUserProgramDataFolder( userData == null ? deriveUserDataFolder( getFamily() ) : Paths.get( userData ) );
		setSharedProgramDataFolder( sharedData == null ? deriveProgramDataFolder( getFamily() ) : Paths.get( sharedData ) );
		setDesktop( desktop );
	}

	private static Arch parseArch( String osArch ) {
		Arch arch;

		// Determine the OS architecture
		if( osArch.matches( "x86" ) || osArch.matches( "i.86" ) ) {
			arch = Arch.X86;
		} else if( "x86_64".equals( osArch ) || "amd64".equals( osArch ) ) {
			arch = Arch.X64;
		} else if( "ppc".equals( osArch ) || "PowerPC".equals( osArch ) ) {
			arch = Arch.PPC;
		} else {
			arch = Arch.UNKNOWN;
		}

		return arch;
	}

	private static Family parseFamily( String osName ) {
		Family family;

		if( osName.contains( "Linux" ) ) {
			family = Family.LINUX;
		} else if( osName.contains( "Windows" ) ) {
			family = Family.WINDOWS;
		} else if( osName.contains( "OS/2" ) ) {
			family = Family.OS2;
		} else if( osName.contains( "SunOS" ) | osName.contains( "Solaris" ) | osName.contains( "HP-UX" ) | osName.contains( "AIX" ) | osName.contains( "FreeBSD" ) ) {
			family = Family.UNIX;
		} else if( osName.contains( "Mac OS" ) ) {
			family = Family.MACOSX;
		} else {
			family = Family.UNKNOWN;
		}

		return family;
	}

	private static String deriveVersion( Family family, String osVersion ) {
		String version;

		if( family == Family.WINDOWS ) {
			version = getExtendedWindowsVersion();
		} else {
			version = osVersion;
		}

		return version;
	}

	private static boolean deriveFileSystemCaseInsensitive() {
		// The fileName must contain upper and lower letters
		String fileName = "TestFileName";
		Path path1 = Paths.get( fileName );
		Path path2 = Paths.get( fileName.toLowerCase() );
		try {
			return Files.isSameFile( path1, path2 );
		} catch( IOException ignored ) {
			return true;
		}
	}

	private static Path deriveUserHomeFolder( String folder ) {
		return Paths.get( folder );
	}

	private static Path deriveUserDataFolder( Family family ) {
		return switch( family ) {
			case WINDOWS -> Paths.get( System.getenv( "appdata" ) );
			case MACOSX -> Paths.get( System.getProperty( "user.home" ), "/Library/Application Support" );
			case LINUX -> Paths.get( System.getProperty( "user.home" ), ".config" );
			default -> Paths.get( System.getProperty( "user.home" ) );
		};
	}

	private static Path deriveProgramDataFolder( Family family ) {
		return switch( family ) {
			case WINDOWS -> Paths.get( System.getenv( "allusersprofile" ) );
			case MACOSX -> Paths.get( "/Library/Application Support" );
			case LINUX -> Paths.get( "/usr/local/share/data" );
			default -> Paths.get( System.getProperty( "user.home" ) );
		};
	}

	private static String deriveDesktop( Family family ) {
		switch( family ) {
			case LINUX -> {
				String xdgDesktop = System.getenv( "XDG_CURRENT_DESKTOP" );
				return xdgDesktop == null ? "UNKNOWN" : xdgDesktop.toUpperCase();
			}
			case MACOSX -> {
				return "MAC";
			}
			case WINDOWS -> {
				return "WINDOWS";
			}
			default -> {
				return "UNKNOWN";
			}
		}
	}

	/**
	 * Determine if user has elevated privileges.
	 *
	 * @return true if the user has elevated privileges.
	 */
	private static boolean deriveAdminUser() {
		if( isWindows() ) {
			try {
				Process process = Runtime.getRuntime().exec( new String[]{ "reg", "query", "\"HKU\\S-1-5-19\"" } );
				process.waitFor();
				return (process.exitValue() == 0);
			} catch( Exception exception ) {
				return canWriteToProgramFiles();
			}
		}
		try {
			Process process = Runtime.getRuntime().exec( new String[]{ "id", "-u" } );
			process.waitFor();

			BufferedReader bufferedReader = new BufferedReader( new InputStreamReader( process.getInputStream() ) );
			return bufferedReader.readLine().equals( "0" );
		} catch( Exception exception ) {
			return System.getProperty( "user.name" ).equals( "root" );
		}
	}

	/**
	 * Determine if the process has the elevated privilege flag set.
	 *
	 * @return true if the process has the elevated privilege flag set.
	 */
	static boolean deriveProcessElevatedFlag() {
		if( isMac() && System.getenv( "__AUTHORIZATION" ) != null ) return true;
		return ELEVATED_PRIVILEGE_VALUE.equals( System.getProperty( PROCESS_PRIVILEGE_KEY ) );
	}

	static void clearProcessElevatedFlag() {
		elevatedProcess = false;
	}

	/**
	 * Get the provider of the operating system.
	 *
	 * @return The provider, or <code>Unknown</code> if the family is unknown
	 */
	public static String getProvider() {
		return switch( family ) {
			case WINDOWS -> "Microsoft";
			case MACOSX -> "Apple";
			case LINUX -> "Community";
			case OS2 -> "IBM";
			default -> "Unknown";
		};
	}

	/**
	 * Check if the operating system is a POSIX system.
	 *
	 * @return true if the operating system is a POSIX system
	 */
	public static boolean isPosix() {
		return family == Family.LINUX || family == Family.MACOSX || family == Family.UNIX;
	}

	/**
	 * Check if the operating system is Linux.
	 *
	 * @return true if the operating system is Linux
	 */
	public static boolean isLinux() {
		return family == Family.LINUX;
	}

	/**
	 * Check if the operating system is Mac OS.
	 *
	 * @return true if the operating system is Mac OS
	 */
	public static boolean isMac() {
		return family == Family.MACOSX;
	}

	/**
	 * Check if the operating system is a Unix variant, including Linux and Mac OS.
	 *
	 * @return true if the operating system is a Unix variant
	 */
	public static boolean isUnix() {
		return family == Family.LINUX || family == Family.MACOSX || family == Family.UNIX;
	}

	/**
	 * Check if the operating system is Windows.
	 *
	 * @return true if the operating system is Windows
	 */
	public static boolean isWindows() {
		return family == Family.WINDOWS;
	}

	/**
	 * Check if the process has elevated privileges.
	 *
	 * @return true if the process has elevated privileges.
	 */
	public static boolean isProcessElevated() {
		return isAdminUser() || isElevatedProcess();
	}

	/**
	 * Check if elevating a process is supported on the current operating system.
	 *
	 * @return true if elevating a process is supported
	 */
	@SuppressWarnings( "unused" )
	public static boolean isElevateProcessSupported() {
		return OperatingSystem.isMac() || OperatingSystem.isUnix() || OperatingSystem.isWindows();
	}

	/**
	 * Check if reducing a process is supported on the current operating system.
	 *
	 * @return true if reducing a process is supported
	 */
	@SuppressWarnings( "unused" )
	public static boolean isReduceProcessSupported() {
		return OperatingSystem.isMac() || OperatingSystem.isUnix();
	}

	/**
	 * Start a process with elevated privileges.
	 *
	 * <p>
	 * If the current process is not already elevated, the builder is
	 * modified to elevate the process before it is started.
	 * </p>
	 *
	 * @param title The name of the program requesting elevated privileges
	 * @param builder The process builder
	 * @return The started process
	 * @throws IOException If an I/O error occurs
	 * @see #elevateProcessBuilder(String, ProcessBuilder)
	 */
	@SuppressWarnings( "unused" )
	public static Process startProcessElevated( String title, ProcessBuilder builder ) throws IOException {
		if( !OperatingSystem.isProcessElevated() ) elevateProcessBuilder( title, builder );
		return builder.start();
	}

	/**
	 * Start a process with reduced privileges.
	 *
	 * <p>
	 * If the current process is elevated, the builder is modified to
	 * reduce the process before it is started.
	 * </p>
	 *
	 * @param builder The process builder
	 * @return The started process
	 * @throws IOException If an I/O error occurs
	 * @see #reduceProcessBuilder(ProcessBuilder)
	 */
	@SuppressWarnings( "unused" )
	public static Process startProcessReduced( ProcessBuilder builder ) throws IOException {
		if( OperatingSystem.isProcessElevated() ) reduceProcessBuilder( builder );
		return builder.start();
	}

	/**
	 * Modify the process builder to attempt to elevate the process privileges when the process is started. The returned ProcessBuilder should not be modified
	 * after this call to avoid problems even though this cannot be enforced.
	 *
	 * @param title The name of the program requesting elevated privileges
	 * @param builder The process builder
	 * @return The process builder with elevate privilege commands
	 * @throws IOException if an error occurs
	 */
	@SuppressWarnings( "UnusedReturnValue" )
	public static ProcessBuilder elevateProcessBuilder( String title, ProcessBuilder builder ) throws IOException {
		if( isMac() ) {
			List<String> command = builder.command();
			String program = command.getFirst();
			String args = command.stream().skip( 1 ).collect( Collectors.joining( " " ) );
			String script = "do shell script \"open -a \\\"" + program + "\\\" --args " + args + "\" with administrator privileges";
			builder.command( List.of( "osascript", "-e", script ) );
		} else {
			List<String> command = getElevateCommands( title );
			command.addAll( builder.command() );
			builder.command( command );
			builder.environment().put( PROCESS_PRIVILEGE_KEY, ELEVATED_PRIVILEGE_VALUE );
		}

		return builder;
	}

	/**
	 * Modify the process builder to reduce the process privileges when the process is started. The returned ProcessBuilder should not be modified after this call
	 * to avoid problems even though this cannot be enforced.
	 *
	 * @param builder The process builder
	 * @return The process builder with reduce privilege commands
	 * @throws IOException if an error occurs
	 */
	@SuppressWarnings( "UnusedReturnValue" )
	public static ProcessBuilder reduceProcessBuilder( ProcessBuilder builder ) throws IOException {
		List<String> command = getReduceCommands();

		if( isWindows() ) {
			// See the following links for further information:
			// http://stackoverflow.com/questions/2414991/how-to-launch-a-program-as-as-a-normal-user-from-a-uac-elevated-installer (comment 2 in answer)
			// http://mdb-blog.blogspot.com/2013/01/nsis-lunch-program-as-user-from-uac.html
			throw new IOException( "Launching a normal processes from an elevated processes is impossible in Windows." );
		} else {
			command.addAll( builder.command() );
			builder.command( command );
		}

		builder.command( command );

		return builder;
	}

	/**
	 * Get the name of the Java launcher executable.
	 *
	 * <p>
	 * If the JPackage application path is set, the name of that application
	 * is used; otherwise the name is taken from the
	 * {@value #CUSTOM_LAUNCHER_NAME} system property if it is set;
	 * otherwise it is <code>javaw</code> on Windows and <code>java</code>
	 * on all other systems. The executable suffix for the current operating
	 * system is appended.
	 * </p>
	 *
	 * @return The name of the Java launcher executable
	 * @see #getExeSuffix()
	 */
	public static String getJavaLauncherName() {
		String launcherName;

		// Custom launcher
		String customLauncherName = System.getProperty( CUSTOM_LAUNCHER_NAME );
		launcherName = Objects.requireNonNullElseGet( customLauncherName, () -> isWindows() ? "javaw" : "java" );

		// JPackage launcher
		if( System.getProperty( JPACKAGE_APP_PATH ) != null ) {
			// This might have the EXE suffix
			Path jPackageAppPath = Path.of( System.getProperty( JPACKAGE_APP_PATH ).replace( "\\", "//" ) );
			launcherName = FileUtil.removeExtension( jPackageAppPath.getFileName().toString() );
		}

		return launcherName + getExeSuffix();
	}

	public static String getJavaJPackageRoot() {
		// Custom root
		String jPackageRoot = System.getProperty( CUSTOM_JPACKAGE_ROOT );
		if( jPackageRoot != null ) return jPackageRoot;

		// JPackage root
		if( System.getProperty( JPACKAGE_APP_PATH ) != null ) {
			Path root = Paths.get( System.getProperty( JPACKAGE_APP_PATH ) );
			if( isWindows() ) {
				return root.getParent().toString();
			} else if( isMac() ) {
				return root.getParent().getParent().getParent().toString();
			} else {
				return root.getParent().getParent().toString();
			}
		}

		// Official root
		return System.getProperty( "java.home" );
	}

	/**
	 * Convenience method to get the JPackage launcher path.
	 *
	 * @return The JPackage launcher path.
	 */
	@SuppressWarnings( "unused" )
	public static Path getJPackageAppPath() {
		String path = System.getProperty( JPACKAGE_APP_PATH );
		return path == null ? null : Path.of( path );
	}

	/**
	 * Get the Java VM launcher path. Prior to Java 14 this returns the official
	 * java launcher that comes with the runtime. Starting with Java 14, if the
	 * java.launcher.path (set by the launcher) and the java.launcher.name (set
	 * by the application) are both set, then this returns the path to the
	 * custom launcher. Starting with Java 17, the java launcher path is now in
	 * jpackage.app-path and can be returned directly.
	 *
	 * @return The Java VM launcher path
	 */
	public static String getJavaLauncherPath() {
		// Custom launcher
		String launcherPath = System.getProperty( CUSTOM_LAUNCHER_PATH );
		if( launcherPath != null ) return launcherPath + File.separator + getJavaLauncherName();

		// JPackage launcher
		if( System.getProperty( JPACKAGE_APP_PATH ) != null ) return System.getProperty( JPACKAGE_APP_PATH );

		// Official launcher
		return System.getProperty( "java.home" ) + File.separator + "bin" + File.separator + getJavaLauncherName();
	}

	/**
	 * Returns the total system memory in bytes or -1 if it cannot be determined.
	 *
	 * @return The total system memory in bytes or -1 if it cannot be determined.
	 */
	@SuppressWarnings( "unused" )
	public static long getTotalSystemMemory() {
		long memory = -1;
		try {
			memory = ((com.sun.management.OperatingSystemMXBean)ManagementFactory.getOperatingSystemMXBean()).getTotalMemorySize();
		} catch( Throwable throwable ) {
			// Intentionally ignore exception.
		}
		return memory;
	}

	/**
	 * Get a standard user folder for the operating system.
	 *
	 * <p>
	 * On Linux, the folder is determined by invoking the
	 * <code>xdg-user-dir</code> command, with the <code>PHOTOS</code>
	 * folder mapped to <code>PICTURES</code>. On all other systems, the
	 * folder is a sub-folder of the user home folder. The results are
	 * cached until the cache is cleared by {@link #reset()}.
	 * </p>
	 *
	 * @param folder The user folder to get
	 * @return The path of the user folder
	 */
	public static Path getUserFolder( UserFolder folder ) {
		if( userFolderCache.containsKey( folder ) ) return userFolderCache.get( folder );

		Path userFolder = null;

		if( family == Family.LINUX ) userFolder = getXdgUserFolder( folder );

		if( userFolder == null ) {
			userFolder = switch( folder ) {
				case DESKTOP -> userHomeFolder.resolve( "Desktop" );
				case DOCUMENTS -> userHomeFolder.resolve( "Documents" );
				case DOWNLOAD -> userHomeFolder.resolve( "Downloads" );
				case MUSIC -> userHomeFolder.resolve( "Music" );
				case PHOTOS -> userHomeFolder.resolve( "Pictures" );
				case VIDEOS -> userHomeFolder.resolve( "Videos" );
			};
		}

		userFolderCache.put( folder, userFolder );

		return userFolder;
	}

	/**
	 * Get the program data folder for the operating system using the program
	 * identifier and/or name. The program identifier is normally all lower-case
	 * with no spaces. The name can be mixed case with spaces. Windows systems
	 * use the name instead of the identifier to generate the program data folder
	 * path.
	 *
	 * @param identifier The program identifier
	 * @param name The program name
	 * @return The user program data folder
	 */
	public static Path getUserProgramDataFolder( String identifier, String name ) {
		return switch( family ) {
			case MACOSX, WINDOWS -> getUserProgramDataFolder().resolve( name );
			case LINUX -> getUserProgramDataFolder().resolve( identifier );
			default -> getUserProgramDataFolder().resolve( "." + identifier );
		};
	}

	/**
	 * Get the shared program data folder for the operating system using the
	 * program identifier and/or name. The program identifier is normally all
	 * lower-case with no spaces. The name can be mixed case with spaces.
	 * Windows systems use the name instead of the identifier to generate the
	 * program data folder path.
	 *
	 * @param identifier The program identifier
	 * @param name The program name
	 * @return The shared program data folder
	 */
	public static Path getSharedProgramDataFolder( String identifier, String name ) {
		return switch( family ) {
			case MACOSX, WINDOWS -> getSharedProgramDataFolder().resolve( name );
			case LINUX -> getSharedProgramDataFolder().resolve( identifier );
			default -> getSharedProgramDataFolder().resolve( "." + identifier );
		};
	}

	/**
	 * Resolve the path to a native library for the current platform and
	 * architecture.
	 *
	 * <p>
	 * The path is composed of the platform folder, the architecture
	 * folder, and the mapped library name, for example
	 * <code>linux/x86_64/libfoo.so</code>.
	 * </p>
	 *
	 * @param libname The base name of the native library
	 * @return The platform-specific path of the native library
	 */
	public static String resolveNativeLibPath( String libname ) {
		return String.format( "%s/%s/%s", getPlatformFolder(), getArchitectureFolder(), mapLibraryName( libname ) );
	}

	/**
	 * Get the executable file suffix for the current operating system.
	 *
	 * @return <code>.exe</code> on Windows, the empty string otherwise
	 */
	public static String getExeSuffix() {
		return isWindows() ? ".exe" : "";
	}

	/**
	 * Get a string representation of the operating system, composed of
	 * the name, architecture, and version.
	 *
	 * @return A string of the form <code>name arch version</code>
	 */
	@SuppressWarnings( "unused" )
	public static String asString() {
		return getName() + " " + getArch() + " " + getVersion();
	}

	private static String getExtendedWindowsVersion() {
		try {
			Process process = new ProcessBuilder( "cmd", "/Q", "/C", "ver" ).start();
			BufferedReader reader = new BufferedReader( new InputStreamReader( process.getInputStream() ) );
			String line;
			while( (line = reader.readLine()) != null ) {
				if( line.trim().isEmpty() ) continue;
				return line.substring( "Microsoft Windows [Version ".length(), line.length() - 1 );
			}
		} catch( Exception exception ) {
			// Intentionally ignore exception
		}
		return System.getProperty( "os.version" );
	}

	private static String mapLibraryName( String libname ) {
		return switch( family ) {
			case LINUX -> "lib" + libname + ".so";
			case MACOSX -> "lib" + libname + ".jnilib";
			case WINDOWS -> libname + ".dll";
			default -> System.mapLibraryName( libname );
		};
	}

	private static String getArchitectureFolder() {
		return switch( arch ) {
			case X86 -> "x86";
			case X64 -> "x86_64";
			default -> arch.name().toLowerCase();
		};
	}

	private static String getPlatformFolder() {
		return family == Family.WINDOWS ? "win" : family.name().toLowerCase();
	}

	private static boolean canWriteToProgramFiles() {
		if( !OperatingSystem.isWindows() ) return false;
		try {
			String programFilesFolder = System.getenv( "ProgramFiles" );
			if( programFilesFolder == null ) programFilesFolder = "C:\\Program Files";
			File privilegeCheckFile = new File( programFilesFolder, "privilege.check.txt" );
			return privilegeCheckFile.createNewFile() && privilegeCheckFile.delete();
		} catch( IOException exception ) {
			return false;
		}
	}

	private static List<String> getElevateCommands( String title ) throws IOException {
		List<String> commands = new ArrayList<>();

		if( isMac() ) {
			// Elevation is done with a script wrapper
			// Do not add anything to the commands here
			return commands;
		} else if( isUnix() ) {
			File pkexec = new File( "/usr/bin/pkexec" );
			File gksudo = new File( "/usr/bin/gksudo" );
			File kdesudo = new File( "/usr/bin/kdesudo" );
			if( pkexec.exists() ) {
				commands.add( "/usr/bin/pkexec" );
			} else if( gksudo.exists() ) {
				commands.add( "/usr/bin/gksudo" );
				commands.add( "-D" );
				commands.add( title );
				commands.add( "--" );
			} else if( kdesudo.exists() ) {
				commands.add( "/usr/bin/kdesudo" );
				commands.add( "--" );
			} else {
				commands.add( "xterm" );
				commands.add( "-title" );
				commands.add( title );
				commands.add( "-e" );
				commands.add( "sudo" );
			}
		} else if( isWindows() ) {
			commands.add( "wscript" );
			commands.add( extractWinElevate().getPath() );
		}

		return commands;
	}

	private static List<String> getReduceCommands() {
		List<String> commands = new ArrayList<>();

		// NOTE It is not possible to reduce the process privilege on Windows
		// > commands.add( "runas" );
		// > commands.add( "/trustlevel:0x20000" );

		if( isPosix() ) {
			commands.add( "su" );
			commands.add( "-" );
			commands.add( System.getenv( "SUDO_USER" ) );
			commands.add( "--" );
		}

		return commands;
	}

	private static File extractWinElevate() throws IOException {
		return extractWinElevate( "elevate.js" );
	}

	@SuppressWarnings( "SameParameterValue" )
	private static File extractWinElevate( String name ) throws IOException {
		InputStream source = OperatingSystem.class.getResourceAsStream( "/elevate/win/elevate.js" );
		File elevator = new File( System.getProperty( "java.io.tmpdir" ), name ).getCanonicalFile();
		return extractElevator( source, elevator );
	}

	private static File extractMacElevate() throws IOException {
		return extractMacElevate( "elevate" );
	}

	@SuppressWarnings( "SameParameterValue" )
	private static File extractMacElevate( String name ) throws IOException {
		InputStream source = OperatingSystem.class.getResourceAsStream( "/elevate/mac/elevate" );
		File elevator = new File( System.getProperty( "java.io.tmpdir" ), name ).getCanonicalFile();
		return extractElevator( source, elevator );
	}

	private static File extractElevator( InputStream source, File elevator ) throws IOException {
		try( source; FileOutputStream target = new FileOutputStream( elevator ) ) {
			IoUtil.copy( source, target );
		}
		if( !elevator.setExecutable( true ) ) throw new IOException( "Failed to set execute permission on " + elevator );
		return elevator;
	}

	private static Path getXdgUserFolder( UserFolder folder ) {
		String xdgName = folder.name();
		if( folder == UserFolder.PHOTOS ) xdgName = "PICTURES";
		ProcessBuilder builder = new ProcessBuilder( "xdg-user-dir", xdgName );
		try {
			Process process = builder.start();
			StringWriter writer = new StringWriter();
			IoUtil.copy( process.getInputStream(), writer, StandardCharsets.UTF_8 );
			process.waitFor();
			String result = writer.toString().trim();
			if( result.isEmpty() ) return null;
			// Replace the system property home with the defined user home folder
			result = result.replace( System.getProperty( "user.home" ), userHomeFolder.toString() );
			// If the result is the same as the user home folder, return null
			if( result.equals( userHomeFolder.toString() ) ) return null;
			return Paths.get( result );
		} catch( IOException exception ) {
			log.atDebug().log( "IO error getting XDG user folder for {}", folder, exception );
			return null;
		} catch( InterruptedException exception ) {
			log.atDebug().log( "Interrupted getting XDG user folder for {}", folder, exception );
			return null;
		}
	}

	/**
	 * The architectures of the operating system.
	 */
	public enum Arch {
		X86,
		X64,
		PPC,
		UNKNOWN
	}

	/**
	 * The families of operating systems.
	 */
	public enum Family {
		LINUX,
		// When MACOSX was changed to just MACOS, it broke some things
		MACOSX,
		WINDOWS,
		UNIX,
		OS2,
		UNKNOWN
	}

	/**
	 * The standard user folders of the operating system.
	 */
	public enum UserFolder {
		DESKTOP,
		DOCUMENTS,
		DOWNLOAD,
		MUSIC,
		PHOTOS,
		VIDEOS
	}

}
