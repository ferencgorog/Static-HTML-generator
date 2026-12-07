import java.io.File;

public class GalleryGenerator
{

    private final File rootDirectory;

    public GalleryGenerator(File rootDirectory)
    {
        this.rootDirectory = rootDirectory;
    }

    public void generate()
    {
        processDirectory(rootDirectory, 0);
    }

    private void processDirectory(File dir, int depth)
    {
        DirectoryProcessor processor = new DirectoryProcessor(dir, depth);
        processor.process();

        File[] entries = dir.listFiles();
        if (entries == null)
        {
            return;
        }

        for (File entry : entries)
        {
            if (entry.isDirectory())
            {
                processDirectory(entry, depth + 1);
            }
        }
    }
}