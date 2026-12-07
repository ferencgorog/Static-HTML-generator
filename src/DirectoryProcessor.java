import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class DirectoryProcessor
{

    private final File directory;
    private final int depth;

    public DirectoryProcessor(File directory, int depth)
    {
        this.directory = directory;
        this.depth = depth;
    }

    public void process()
    {
        logCurrentDirectory();

        File[] allEntries = directory.listFiles();
        if (allEntries == null)
        {
            allEntries = new File[0];
        }

        Arrays.sort(allEntries, new FileNameComparator());

        List<File> subDirs = new ArrayList<>();
        List<File> images = new ArrayList<>();

        for (File entry : allEntries)
        {
            if (entry.isDirectory())
            {
                subDirs.add(entry);
            } else if (entry.isFile() && isSupportedImage(entry.getName()))
            {
                images.add(entry);
            }
        }

        String startPageHref = buildStartPageHref();

        for (int i = 0; i < images.size(); i++)
        {
            generateImageHtml(images.get(i), images, i, startPageHref);
        }

        generateIndexHtml(subDirs, images, startPageHref);
    }

    private void logCurrentDirectory()
    {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String path;
        try
        {
            path = directory.getCanonicalPath();
        }
        catch (IOException e)
        {
            path = directory.getAbsolutePath();
        }
        System.out.println("DEBUG " + timestamp + " Jelenleg feldolgozásban lévő file: " + path);
    }

    private boolean isSupportedImage(String fileName)
    {
        return fileName.endsWith(".jpg") || fileName.endsWith(".png") || fileName.endsWith(".jpeg");
    }

    private String getBaseNameWithoutExtension(String fileName)
    {
        int dotIndex = fileName.lastIndexOf('.');
        return (dotIndex > 0) ? fileName.substring(0, dotIndex) : fileName;
    }

    private String buildStartPageHref()
    {
        if (depth == 0)
        {
            return "index.html";
        }
        return "../".repeat(depth) + "index.html";
    }

    private void generateImageHtml(File imageFile, List<File> images, int index, String startPageHref)
    {
        String imageName = imageFile.getName();
        String baseName = getBaseNameWithoutExtension(imageName);
        File htmlOut = new File(directory, baseName + ".html");

        String prevHref = (index > 0)
                ? getBaseNameWithoutExtension(images.get(index - 1).getName()) + ".html"
                : "#";

        String nextHref = (index < images.size() - 1)
                ? getBaseNameWithoutExtension(images.get(index + 1).getName()) + ".html"
                : "#";

        String htmlContent = """
                <!DOCTYPE html>
                <html lang="hu">
                <head>
                    <meta charset="UTF-8">
                    <title>%s</title>
                </head>
                <body>
                    <p><a href="%s">Start Page</a></p>
                    <p><a href="index.html">^^</a></p>
                    <p>
                        <a href="%s">&lt;&lt;</a>
                        <strong>%s</strong>
                        <a href="%s">&gt;&gt;</a>
                    </p>
                    <p>
                        <a href="%s">
                            <img src="%s" alt="%s" style="max-width: 90%%; height: auto;">
                        </a>
                    </p>
                </body>
                </html>
                """.formatted(
                escapeHtml(imageName),
                escapeHtml(startPageHref),
                escapeHtml(prevHref),
                escapeHtml(imageName),
                escapeHtml(nextHref),
                escapeHtml(nextHref),
                escapeHtml(imageName),
                escapeHtml(imageName)
        );

        writeFile(htmlOut, htmlContent);
    }

    private void generateIndexHtml(List<File> subDirs, List<File> images, String startPageHref)
    {
        File indexOut = new File(directory, "index.html");

        StringBuilder dirsHtml = new StringBuilder();
        if (depth > 0)
        {
            dirsHtml.append("        <li><a href=\"../index.html\">&lt;&lt;</a></li>\n");
        }

        for (File subDir : subDirs)
        {
            String dirName = subDir.getName();
            dirsHtml.append("        <li><a href=\"")
                    .append(escapeHtml(dirName))
                    .append("/index.html\">")
                    .append(escapeHtml(dirName))
                    .append("</a></li>\n");
        }

        StringBuilder imagesHtml = new StringBuilder();
        for (File img : images)
        {
            String imgName = img.getName();
            String imgHtmlName = getBaseNameWithoutExtension(imgName) + ".html";
            imagesHtml.append("        <li><a href=\"")
                    .append(escapeHtml(imgHtmlName))
                    .append("\">")
                    .append(escapeHtml(imgName))
                    .append("</a></li>\n");
        }

        String htmlContent = """
                <!DOCTYPE html>
                <html lang="hu">
                <head>
                    <meta charset="UTF-8">
                    <title>Index - %s</title>
                </head>
                <body>
                    <p><a href="%s">Start Page</a></p>
                    <h2>Directories:</h2>
                    <ul>
                %s    </ul>
                    <h2>Images:</h2>
                    <ul>
                %s    </ul>
                </body>
                </html>
                """.formatted(
                escapeHtml(directory.getName()),
                escapeHtml(startPageHref),
                dirsHtml.toString(),
                imagesHtml.toString()
        );

        writeFile(indexOut, htmlContent);
    }

    private void writeFile(File target, String content)
    {
        try (FileWriter writer = new FileWriter(target, StandardCharsets.UTF_8))
        {
            writer.write(content);
        }
        catch (IOException e)
        {
            System.err.println("Hiba a fájl írása közben (" + target.getAbsolutePath() + "): " + e.getMessage());
        }
    }

    private String escapeHtml(String text)
    {
        return text
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}