package org.astu.neural;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;

/**
 *
 * @author ivan
 */
public class NNFileUtils {

    private static final Logger log = LoggerFactory.getLogger(NNFileUtils.class);

    private static final String FILE_SIGNATURE = "NeuralNet";

    public static boolean save(NeuralNet neuralNet, String fileName) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(fileName))) {
            oos.writeUTF(FILE_SIGNATURE);
            oos.writeObject(neuralNet);
            return true;
        } catch (IOException ex) {
            log.error("Error while saving model", ex);
        }
        return false;
    }

    public static NeuralNet open(String fileName) {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(fileName))) {
            String signature = ois.readUTF();
            if (signature.equals(FILE_SIGNATURE)) {
                return (NeuralNet) ois.readObject();
            }
        } catch (IOException | ClassNotFoundException ex) {
            log.error("Error while reading model", ex);
        }
        return null;
    }
}
