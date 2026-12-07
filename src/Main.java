import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// cmd-ben kitörölni a mappa .html állományait:
// 1. cd "C:\elérési\út"
// 2. del /s /q *.html

public class Main
{

    public static void main(String[] args)
    {
        if (args.length != 1)
        {
            System.err.println("Hiba: Pontosan egy paramétert (a gyökérkönyvtár elérési útját) kell megadni!");
            System.exit(1);
        }

        File rootDir = new File(args[0]);
        if (!rootDir.exists())
        {
            System.err.println("Hiba: A megadott elérési út nem létezik: " + args[0]);
            System.exit(1);
        }
        if (!rootDir.isDirectory())
        {
            System.err.println("Hiba: A megadott elérési út nem könyvtár (hanem fájl): " + args[0]);
            System.exit(1);
        }

        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String projectDir = new File("").getAbsolutePath();
        String canonicalRoot = getCanonicalPathSafe(rootDir);

        System.out.println("INFO:  " + timestamp + " Main: Project könyvtára: " + projectDir);
        System.out.println("INFO:  " + timestamp + " Main: Gyökér könyvtár: " + canonicalRoot);

        GalleryGenerator generator = new GalleryGenerator(rootDir);
        generator.generate();
    }

    private static String getCanonicalPathSafe(File file)
    {
        try
        {
            return file.getCanonicalPath();
        }
        catch (Exception e)
        {
            return file.getAbsolutePath();
        }
    }
}