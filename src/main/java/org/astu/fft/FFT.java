package org.astu.fft;

import static java.lang.Math.*;

/**
 * Fast Fourier Transform
 *
 * @author ivan
 */
public class FFT {

    private ComplexNumber[] exps;   // коэффициенты (комплексная экспонента)
    private int[] reverse;          // индексы для перестановки коэф. (необходим для прореживания по времени)
    private SmoothWindow window;
    private int basis;              // основание FFT (степень двойки)
    private int size;               // размерность FFT

    public FFT(int basis) {
        if (basis < 1) {
            throw new IllegalArgumentException("Illegal basis of FFT");
        }

        this.basis = basis;
        size = 1 << basis;          // 2^basis
        int halfSize = size / 2;

        // необходимые для FFT коэффициенты (комплексная экспонента)
        exps = new ComplexNumber[halfSize];
        for (int n = 0; n < halfSize; n++) {
            double x = 2. * PI * n / size;
            exps[n] = new ComplexNumber(cos(x), sin(x));
        }

        // reverse[i] хранит зеркальное отображение значения i в двоичной с.с.
        // например: i = 26 (11010b), тогда reverse[26] = 11 (01011b)
        reverse = new int[size];
        for (int i = 0; i < size; i++) {
            reverse[i] = 0;
            // смотрим, что стоит на позиции ((i>>j)&1) : 0 или 1
            // и ставим его на позицию (basis-j-1) в reverse[i]
            for (int j = 0; j < basis; j++) {
                reverse[i] |= (((i >> j) & 1) << (basis - j - 1));
            }
        }
    }

    public FFT(int basis, SmoothWindow.Type windowType) {
        this(basis);
        window = new SmoothWindow(windowType, size);
    }

    public int getSize() {
        return size;
    }

    /**
     * Вычисление ненормированных коэффициентов Фурье
     *
     * @return ненормированные коэффициенты Фурье
     */
    private ComplexNumber[] calculateFourierCoefs(double[] data) {
        // прореживание по времени
        ComplexNumber[] fourierCoefs = new ComplexNumber[size];
        for (int n = 0; n < size; n++) {
            fourierCoefs[n] = new ComplexNumber(data[reverse[n]], 0);
        }

        // вспомогательные указатели source и destination при вычислении чередуются
        ComplexNumber[] src = fourierCoefs;
        ComplexNumber[] dest = new ComplexNumber[size];

        // непосредственно само преобразование
        for (int degree = 1; degree <= basis; degree++) {
            int mergeSize = 1 << degree;                // длина объединяемых частей (2^degree)
            int mergeHalfSize = mergeSize >> 1;         // mergeSize / 2

            for (int i = 0; i < mergeHalfSize; i++) {
                int coefIndex = i * (1 << (basis - degree));

                for (int j = 0; j < size; j += mergeSize) {
                    int left = j + i;
                    int right = left + mergeHalfSize;

                    // преобразование бабочки БПФ
                    double real = src[right].re() * exps[coefIndex].re() - src[right].im() * exps[coefIndex].im();
                    double imag = src[right].re() * exps[coefIndex].im() + src[right].im() * exps[coefIndex].re();

                    dest[left] = new ComplexNumber(src[left].re() + real, src[left].im() + imag);
                    dest[right] = new ComplexNumber(src[left].re() - real, src[left].im() - imag);
                }
            }

            // на текущей итерации результаты в destination
            // source и destination меняются местами
            ComplexNumber[] tmp = src;
            src = dest;
            dest = tmp;
        }

        // смотрим, в каком массиве оказались коэффициенты, и копируем в результирующий массив
        if (basis % 2 == 0) {
            fourierCoefs = src;
        } else {
            fourierCoefs = dest;
        }

        return fourierCoefs;
    }

    /**
     * БПФ
     *
     * @param source исходные данные
     * @return
     */
    public double[] process(double[] source) {
        if (source.length != size) {
            throw new IllegalArgumentException("Illegal source data");
        }

        double[] data = window.apply(source);

        ComplexNumber[] fourierCoefs = calculateFourierCoefs(data);

        // нормализация коэффициентов
        int halfSize = size / 2;
        double[] result = new double[halfSize];
        for (int i = 0; i < halfSize; i++) {
            result[i] = sqrt(fourierCoefs[i].re() * fourierCoefs[i].re() + fourierCoefs[i].im() * fourierCoefs[i].im()) / size;
        }

        return result;
    }
}
