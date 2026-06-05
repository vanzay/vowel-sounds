package org.astu.neural;

import java.io.Serializable;

/**
 *
 * @author ivan
 */
class Neuron implements Serializable {

    double in;
    double out;
    transient double Ex;    // in error
    transient double Ey;    // out error
    Link[] links;           // links to neurons to the next layer
}
