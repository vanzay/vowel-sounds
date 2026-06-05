package org.astu.neural;

import java.io.Serializable;

/**
 *
 * @author ivan
 */
class Link implements Serializable {

    double weight;
    transient double delta;     // weight delta
    transient double Ew;        // weight error
    transient byte sign;        // error sign from the previous step
}
