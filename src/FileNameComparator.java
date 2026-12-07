import java.io.File;
import java.util.Comparator;

public class FileNameComparator implements Comparator<File>
{
    @Override
    public int compare(File first, File second)
    {
        return first.getName().compareToIgnoreCase(second.getName());
    }
}