package org.astu.dataset;

import java.io.Serializable;

/**
 *
 * @author ivan
 */
public record DatasetItem(int target, double[] data) implements Serializable {
}
