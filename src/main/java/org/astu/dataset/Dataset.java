package org.astu.dataset;

import org.astu.util.ProgressObserver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Consumer;

/**
 * Dataset base functionality
 *
 * @author ivan
 */
public abstract class Dataset {

    private static final Logger log = LoggerFactory.getLogger(Dataset.class);

    private File file;

    public File getFile() {
        return file;
    }

    public void setFile(File file) {
        this.file = file;
    }

    public abstract List<double[]> handleFile(File file) throws UnsupportedDatasetFileException, IOException;

    public int build(List<List<String>> files, ProgressObserver observer) throws UnsupportedDatasetFileException, IOException {
        observer.setMaximum(files.size());
        observer.setValue(0);

        int dataCount = 0;
        Path tmpDatasetPath = Files.createTempFile("dataset", ".tmp");

        try (ObjectOutputStream os = new ObjectOutputStream(new FileOutputStream(tmpDatasetPath.toFile()))) {
            for (int i = 0; i < files.size(); i++) {
                for (String filePath : files.get(i)) {
                    List<double[]> dataList = handleFile(new File(filePath));
                    for (double[] data : dataList) {
                        os.writeObject(new DatasetItem(i, data));
                    }
                    dataCount += dataList.size();
                }
                observer.setValue(i);
            }
        }

        if (dataCount > 0) {
            copyDataset(tmpDatasetPath.toFile(), dataCount);
        }

        if (!tmpDatasetPath.toFile().delete()) {
            log.warn("Unable to delete temporary file {}", tmpDatasetPath.toFile().getAbsolutePath());
        }

        return dataCount;
    }

    private void copyDataset(File sourceFile, int dataCount) throws IOException {
        try (ObjectOutputStream os = new ObjectOutputStream(new FileOutputStream(getFile()))) {
            os.writeInt(dataCount);
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(sourceFile))) {
                for (int i = 0; i < dataCount; i++) {
                    os.writeUnshared(ois.readObject());
                }
            } catch (ClassNotFoundException e) {
                // normally we can't get here
                throw new RuntimeException(e);
            }
        }
    }

    public int forEachItem(Consumer<DatasetItem> itemConsumer) {
        int dataCount = 1;
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(getFile()))) {
            dataCount = ois.readInt();
            for (int i = 0; i < dataCount; i++) {
                DatasetItem item = (DatasetItem) ois.readObject();
                itemConsumer.accept(item);
            }
        } catch (IOException | ClassNotFoundException ex) {
            log.error("Error reading dataset", ex);
        }
        return dataCount;
    }
}
