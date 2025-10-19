# Background Theory: Adaptive Modulation and BER Simulation

## Abstract

This document presents the theoretical foundations for adaptive modulation schemes and bit error rate (BER) analysis over additive white Gaussian noise (AWGN) channels. We cover digital modulation fundamentals, analytical BER expressions, packet success probability models, adaptive modulation selection algorithms, Monte Carlo simulation methodology, and empirical BER look-up table construction. The treatment emphasizes mathematical rigor while providing practical implementation insights.

---

## Table of Contents

1. [Digital Modulation Fundamentals](#1-digital-modulation-fundamentals)
2. [Channel Model: AWGN](#2-channel-model-awgn)
3. [Bit Error Rate Analysis](#3-bit-error-rate-analysis)
4. [Packet Success Probability](#4-packet-success-probability)
5. [Adaptive Modulation Selection](#5-adaptive-modulation-selection)
6. [Monte Carlo Simulation Methodology](#6-monte-carlo-simulation-methodology)
7. [Empirical BER Look-Up Tables](#7-empirical-ber-look-up-tables)
8. [Performance Metrics and Trade-offs](#8-performance-metrics-and-trade-offs)
---

## 1. Digital Modulation Fundamentals

### 1.1 Overview

Digital modulation maps discrete information bits to continuous-time analog waveforms for transmission over physical channels. The **constellation diagram** represents the set of possible transmitted symbols in the complex plane.

**Key Parameters**:
- $M$ = constellation size (number of symbols)
- $k = \log_2(M)$ = bits per symbol
- $E_s$ = average energy per symbol
- $E_b = E_s / k$ = energy per bit

### 1.2 BPSK (Binary Phase Shift Keying)

**Constellation**: Two antipodal points on the real axis.

$$\mathcal{S}_{\text{BPSK}} = \{-1, +1\}$$

**Normalized Energy**:
$$E_s = \frac{1}{2}(|-1|^2 + |+1|^2) = 1$$

**Bits per Symbol**: $k = 1$

**Gray Mapping**:
| Bit | Symbol |
|-----|--------|
| 0   | -1     |
| 1   | +1     |

**Properties**:
- Maximum Euclidean distance between symbols: $d_{\min} = 2$
- Simplest binary modulation
- Optimal for binary signaling in AWGN

**Physical Interpretation**: Phase of carrier wave represents information (0° for bit 1, 180° for bit 0).

### 1.3 QPSK (Quadrature Phase Shift Keying)

**Constellation**: Four points uniformly distributed on the unit circle.

$$\mathcal{S}_{\text{QPSK}} = \left\{\frac{1}{\sqrt{2}}e^{j\pi(2m+1)/4}\right\}_{m=0}^{3}$$

**Explicit Points**:
$$\mathcal{S}_{\text{QPSK}} = \left\{\frac{1+j}{\sqrt{2}}, \frac{-1+j}{\sqrt{2}}, \frac{-1-j}{\sqrt{2}}, \frac{1-j}{\sqrt{2}}\right\}$$

**Normalized Energy**:
$$E_s = \frac{1}{4}\sum_{i=1}^{4}|s_i|^2 = 1$$

**Bits per Symbol**: $k = 2$

**Gray Mapping** (adjacent symbols differ by 1 bit):
| Bits | Symbol |
|------|--------|
| 00   | $(1+j)/\sqrt{2}$  |
| 01   | $(-1+j)/\sqrt{2}$ |
| 11   | $(-1-j)/\sqrt{2}$ |
| 10   | $(1-j)/\sqrt{2}$  |

**Properties**:
- Minimum distance: $d_{\min} = \sqrt{2}$
- Can be viewed as two independent BPSK channels (I and Q)
- Same BER per bit as BPSK but double the spectral efficiency

**Physical Interpretation**: Phase takes four values (45°, 135°, 225°, 315°), each representing 2 bits.

### 1.4 Square M-QAM (Quadrature Amplitude Modulation)

**Constellation**: Rectangular grid of $M = 2^k$ points, where $M = L^2$ for square QAM ($L = 2^{k/2}$).

**General Form** (for 16-QAM, 64-QAM, 256-QAM):
$$s_{i,q} = \frac{1}{\sqrt{E_s}}\left[(2i - 1 - L)a + j(2q - 1 - L)a\right]$$

Where:
- $i, q \in \{0, 1, \ldots, L-1\}$ are indices for I and Q dimensions
- $a$ is the spacing between adjacent points
- Normalization factor ensures $E_s = 1$

#### 16-QAM Specifics

**Parameters**: $M = 16$, $k = 4$ bits/symbol, $L = 4$

**Constellation** (unnormalized):
$$\mathcal{S}_{16\text{-QAM}} = \{(\pm 1 \pm j), (\pm 1 \pm 3j), (\pm 3 \pm j), (\pm 3 \pm 3j)\}$$

**Average Energy** (unnormalized):
$$E_s = \frac{1}{16}\sum_{i,q}|s_{i,q}|^2 = \frac{1}{16} \cdot 16 \cdot (1^2 + 1^2 + 1^2 + 3^2 + \ldots) = 10$$

**Normalization Factor**: Divide all symbols by $\sqrt{10}$ to achieve $E_s = 1$.

**Minimum Distance**: $d_{\min} = 2/\sqrt{10} \approx 0.632$

#### 64-QAM Specifics

**Parameters**: $M = 64$, $k = 6$ bits/symbol, $L = 8$

**Constellation**: $8 \times 8$ grid with $i, q \in \{0, 1, \ldots, 7\}$

**Average Energy** (before normalization):
$$E_s = \frac{1}{64}\sum_{i=0}^{7}\sum_{q=0}^{7}[(2i - 7)^2 + (2q - 7)^2] = 42$$

**Normalization**: Divide by $\sqrt{42}$ to achieve $E_s = 1$.

**Minimum Distance**: $d_{\min} = 2/\sqrt{42} \approx 0.309$

**Gray Mapping**: Approximate Gray coding where adjacent symbols (horizontally or vertically) differ by 1 bit.

### 1.5 Energy Normalization

**Importance**: Ensures fair comparison across modulation schemes.

**Constraint**: For all constellations $\mathcal{S}$:
$$E_s = \frac{1}{M}\sum_{s \in \mathcal{S}} |s|^2 = 1$$

**Impact on BER**: All analytical formulas assume normalized constellations.

---

## 2. Channel Model: AWGN

### 2.1 Mathematical Model

The **Additive White Gaussian Noise (AWGN)** channel model:

$$r = s + n$$

Where:
- $r \in \mathbb{C}$ = received signal
- $s \in \mathcal{S}$ = transmitted symbol from constellation $\mathcal{S}$
- $n \sim \mathcal{CN}(0, N_0)$ = complex Gaussian noise

**Complex Noise**: Real and imaginary components are independent:
$$n = n_I + jn_Q, \quad n_I, n_Q \sim \mathcal{N}(0, N_0/2)$$

### 2.2 Signal-to-Noise Ratio (SNR)

**Definition**:
$$\text{SNR} = \frac{E_s}{N_0}$$

Where:
- $E_s$ = average symbol energy
- $N_0$ = noise power spectral density (per complex dimension)

**Relationship to $E_b/N_0$**:
$$\frac{E_b}{N_0} = \frac{E_s}{k \cdot N_0} = \frac{\text{SNR}}{k}$$

Where $k = \log_2(M)$ bits per symbol.

**Conversion to dB**:
$$\text{SNR}_{\text{dB}} = 10\log_{10}\left(\frac{E_s}{N_0}\right)$$

### 2.3 Noise Variance

For normalized constellations ($E_s = 1$):

$$\sigma^2 = \frac{N_0}{2} = \frac{1}{2 \cdot \text{SNR}} = \frac{1}{2 \cdot 10^{\text{SNR}_{\text{dB}}/10}}$$

Where $\sigma^2$ is the variance per real dimension (I or Q).

**Total noise power per complex sample**: $N_0 = 2\sigma^2$

---

## 3. Bit Error Rate Analysis

### 3.1 Q-Function and Error Function

**Q-Function**: Tail probability of standard normal distribution.

$$Q(x) = \frac{1}{\sqrt{2\pi}}\int_x^{\infty} e^{-t^2/2} dt = \frac{1}{2}\text{erfc}\left(\frac{x}{\sqrt{2}}\right)$$

**Complementary Error Function**:
$$\text{erfc}(z) = \frac{2}{\sqrt{\pi}}\int_z^{\infty} e^{-t^2} dt = 1 - \text{erf}(z)$$

**Relationship**:
$$Q(x) = \frac{1}{2}\text{erfc}\left(\frac{x}{\sqrt{2}}\right) = \frac{1}{2}\left[1 - \text{erf}\left(\frac{x}{\sqrt{2}}\right)\right]$$

**Bounds** (Chernoff bound):
$$Q(x) \leq \frac{1}{2}e^{-x^2/2}, \quad x > 0$$

### 3.2 BPSK Bit Error Rate

**Derivation**: Binary decision on received signal $r = s + n$ where $s \in \{-1, +1\}$.

**Decision Boundary**: $\text{Re}(r) = 0$

**Error Probability** (transmitting $s = +1$):
$$P_e = P(n < -1) = Q\left(\frac{1}{\sigma}\right) = Q\left(\sqrt{\frac{2E_s}{N_0}}\right)$$

**General Formula**:
$$P_b^{\text{BPSK}} = Q\left(\sqrt{\frac{2E_b}{N_0}}\right) = Q\left(\sqrt{2\gamma_b}\right)$$

Where $\gamma_b = E_b/N_0$ is the SNR per bit.

**Alternative Form**:
$$P_b^{\text{BPSK}} = \frac{1}{2}\text{erfc}\left(\sqrt{\frac{E_b}{N_0}}\right)$$

### 3.3 QPSK Bit Error Rate

**Key Insight**: QPSK can be decomposed into two independent BPSK channels (I and Q).

**Symbol Error Rate (SER)**:
$$P_s = 1 - (1 - P_e^I)(1 - P_e^Q) \approx 2P_e - P_e^2$$

For high SNR: $P_s \approx 2P_e$

**Bit Error Rate** (with Gray mapping):
$$P_b^{\text{QPSK}} = Q\left(\sqrt{\frac{2E_b}{N_0}}\right) = P_b^{\text{BPSK}}$$

**Note**: Same BER per bit as BPSK because each dimension carries one bit independently.

**Alternative Expression**:
$$P_b^{\text{QPSK}} = \frac{1}{2}\text{erfc}\left(\sqrt{\frac{E_b}{N_0}}\right)$$

### 3.4 Square M-QAM Bit Error Rate

**Approximate Formula** (high SNR, Gray coding):

$$P_b^{\text{M-QAM}} \approx \frac{4}{k}\left(1 - \frac{1}{\sqrt{M}}\right) Q\left(\sqrt{\frac{3k \gamma_b}{M-1}}\right)$$

Where:
- $k = \log_2(M)$ bits per symbol
- $\gamma_b = E_b/N_0$
- $M$ = constellation size

**Derivation Sketch**:
1. Symbol error probability for square QAM:
   $$P_s \approx 4\left(1 - \frac{1}{\sqrt{M}}\right)Q\left(\sqrt{\frac{3E_s}{(M-1)N_0}}\right)$$

2. Convert to BER assuming Gray coding (1 bit error per symbol error on average):
   $$P_b \approx \frac{P_s}{k}$$

3. Substitute $E_s = k E_b$:
   $$P_b \approx \frac{4}{k}\left(1 - \frac{1}{\sqrt{M}}\right)Q\left(\sqrt{\frac{3k E_b}{(M-1)N_0}}\right)$$

**Specific Cases**:

**16-QAM** ($M = 16$, $k = 4$):
$$P_b^{16\text{-QAM}} \approx \frac{3}{4}Q\left(\sqrt{\frac{4E_b}{5N_0}}\right) = \frac{3}{4}Q\left(\sqrt{0.8\gamma_b}\right)$$

**64-QAM** ($M = 64$, $k = 6$):
$$P_b^{64\text{-QAM}} \approx \frac{7}{6}Q\left(\sqrt{\frac{2E_b}{7N_0}}\right) = \frac{7}{6}Q\left(\sqrt{\frac{2\gamma_b}{7}}\right)$$

### 3.5 Numerical Stability

**Clamping**: To avoid numerical issues (underflow/overflow):

$$P_b = \max\left(10^{-12}, \min\left(P_b^{\text{raw}}, 0.5\right)\right)$$

**Rationale**:
- **Lower bound** ($10^{-12}$): Prevents log(0) in information-theoretic calculations
- **Upper bound** (0.5): BER cannot exceed random guessing for binary decisions

---

## 4. Packet Success Probability

### 4.1 Independent Bit Error Model

**Assumption**: Bit errors are independent and identically distributed (i.i.d.) across packet.

**Packet Success Probability**: Probability that all $L$ bits are received correctly.

$$P_s = (1 - P_b)^L$$

Where:
- $P_b$ = bit error probability
- $L$ = packet length in bits

**Packet Error Rate (PER)**:
$$\text{PER} = 1 - P_s = 1 - (1 - P_b)^L$$

### 4.2 Approximations

**Small $P_b$ Approximation** ($P_b \ll 1$):

Using Taylor expansion: $(1 - P_b)^L \approx 1 - LP_b$

$$\text{PER} \approx LP_b$$

**Example**: For $L = 12000$ bits (1500 bytes) and $P_b = 10^{-5}$:
$$P_s = (1 - 10^{-5})^{12000} \approx e^{-0.12} \approx 0.887$$

### 4.3 Effective Throughput Metric

**Expected Delivered Bits per Symbol**:

$$\eta = k \cdot P_s = k \cdot (1 - P_b)^L$$

Where $k = \log_2(M)$ is bits per symbol.

**Physical Interpretation**: Average number of correct information bits conveyed per transmitted symbol, accounting for packet failures.

**Trade-off**: Higher-order modulation ($k$ large) achieves more bits per symbol, but higher $P_b$ reduces $P_s$, thus reducing $\eta$.

---

## 5. Adaptive Modulation Selection

### 5.1 Problem Formulation

**Objective**: Select the modulation scheme that maximizes effective throughput given estimated channel conditions.

**Inputs**:
- $\hat{\gamma}$ = estimated SNR (may differ from true $\gamma$)
- $\mathcal{M}$ = set of candidate modulations {BPSK, QPSK, 16-QAM, 64-QAM, ...}
- $L$ = packet length in bits

**Output**: $m^* \in \mathcal{M}$ = selected modulation

### 5.2 Selection Criterion

For each candidate modulation $m \in \mathcal{M}$, compute:

$$\eta_m(\hat{\gamma}) = k_m \cdot \left(1 - P_b^{(m)}(\hat{\gamma})\right)^L$$

Where:
- $k_m = \log_2(M_m)$ = bits per symbol for modulation $m$
- $P_b^{(m)}(\hat{\gamma})$ = BER for modulation $m$ at estimated SNR $\hat{\gamma}$

**Selection Rule**:
$$m^* = \arg\max_{m \in \mathcal{M}} \eta_m(\hat{\gamma})$$

### 5.3 Operating Regions

The typical SNR operating regions for each modulation, based on empirical and theoretical adaptation, are as follows:

| SNR Range (dB) | Selected Modulation | Rationale                                                                                                                                               |
|----------------|---------------------|---------------------------------------------------------------------------------------------------------------------------------------------------------|
| < 5 dB         | **BPSK**            | Extremely low SNR conditions require maximum robustness. BPSK minimizes bit errors even when the channel is noisy, at the cost of throughput.           |
| 5–12 dB        | **QPSK**            | Offers twice the throughput of BPSK with tolerable BER at midrange SNRs. Serves as a stable baseline modulation for typical wireless channels.          |
| 12–20 dB       | **16-QAM**          | Four bits per symbol provide a significant throughput boost; moderate BER is acceptable at these SNR levels. Ideal for good-quality links.              |
| > 20 dB        | **64-QAM**          | Highest spectral efficiency (6 bits/symbol). Requires clean, high-SNR conditions; BER rises sharply below 20 dB, so used sparingly in adaptive systems. |

These regions are approximate and may shift depending on packet size, estimator bias, and system requirements. For smaller packets, higher-order modulations may be selected at lower SNRs.

### 5.4 Impact of SNR Estimation Error

**Estimation Noise**: $\hat{\gamma} = \gamma_{\text{true}} + \epsilon$, where $\epsilon \sim \mathcal{N}(0, \sigma_{\epsilon}^2)$

**Consequences**:
- **Overestimation** ($\hat{\gamma} > \gamma_{\text{true}}$): Select overly aggressive modulation → high PER, low throughput
- **Underestimation** ($\hat{\gamma} < \gamma_{\text{true}}$): Select conservative modulation → missed throughput opportunity

**Mitigation**:
- Conservative bias: $\hat{\gamma}_{\text{biased}} = \hat{\gamma} - \delta$ (e.g., $\delta = 3$ dB margin)
- Averaging over multiple estimates
- Hysteresis in modulation switching

---

## 6. Monte Carlo Simulation Methodology

### 6.1 Simulation Objectives

- Generate empirical BER vs. SNR curves for validation
- Measure performance under realistic conditions (fading, interference)
- Test adaptive modulation algorithms

### 6.2 Algorithm Overview

**For each SNR point $\gamma$:**

1. **Initialize**: Set bit error counter $N_e = 0$, total bits $N_b = 0$

2. **Transmit Symbol**:
    - Generate random data bits
    - Map bits to constellation symbol $s \in \mathcal{S}$
    - Add AWGN: $r = s + n$, where $n \sim \mathcal{CN}(0, N_0)$

3. **Receive and Detect**:
    - Nearest-neighbor detection: $\hat{s} = \arg\min_{s' \in \mathcal{S}} |r - s'|^2$

4. **Decode and Count Errors**:
    - Map $s$ and $\hat{s}$ to bit sequences
    - Compute Hamming distance: $d_H = \sum_i |b_i \oplus \hat{b}_i|$
    - Update: $N_e \leftarrow N_e + d_H$, $N_b \leftarrow N_b + k$

5. **Stopping Criterion**:
    - Continue until $N_e \geq N_{\text{target}}$ (e.g., 100 errors) or $N_b \geq N_{\max}$

6. **Estimate BER**:
   $$\hat{P}_b = \frac{N_e}{N_b}$$

### 6.3 Noise Generation

**Noise Variance** (per dimension):
$$\sigma^2 = \frac{N_0}{2} = \frac{E_s}{2 \cdot 10^{\text{SNR}_{\text{dB}}/10}}$$

For normalized constellations ($E_s = 1$):
$$\sigma^2 = \frac{1}{2 \cdot 10^{\text{SNR}_{\text{dB}}/10}}$$

**Complex Noise Sample**:
$$n = n_I + jn_Q, \quad n_I, n_Q \sim \mathcal{N}(0, \sigma^2) \text{ (independent)}$$

### 6.4 Detection: Minimum Euclidean Distance

**Decision Rule**:
$$\hat{s} = \arg\min_{s' \in \mathcal{S}} \|r - s'\|^2 = \arg\min_{s' \in \mathcal{S}} |r - s'|^2$$

**Equivalent to Maximum Likelihood (ML)** under AWGN with equal prior probabilities.

### 6.5 Bit Mapping and Gray Coding

**Gray Code Property**: Adjacent symbols differ by exactly one bit.

**Benefits**:
- Symbol errors (to nearest neighbor) cause only 1 bit error on average
- BER ≈ SER / $k$ for high SNR

**Example: 16-QAM Gray Mapping**:
| Symbol (I,Q) | Bits (b3 b2 b1 b0) |
|--------------|--------------------|
| (3, 3)       | 0000               |
| (3, 1)       | 0001               |
| (3, -1)      | 0011               |
| (3, -3)      | 0010               |
| ...          | ...                |

**Implementation**: Map symbol index to bit sequence via lookup table.

### 6.6 Confidence Intervals

**Standard Error** of BER estimate:
$$\sigma_{\hat{P}_b} = \sqrt{\frac{P_b(1 - P_b)}{N_b}} \approx \sqrt{\frac{P_b}{N_b}}$$

**95% Confidence Interval**:
$$\hat{P}_b \pm 1.96 \sigma_{\hat{P}_b}$$

**Required Samples** for target accuracy:
$$N_b \geq \frac{1.96^2 \cdot P_b}{\epsilon^2}$$

For $\epsilon = 0.1 P_b$ (10% relative error): $N_b \geq 384/P_b$

**Example**: For $P_b = 10^{-4}$, need $N_b \geq 3.84 \times 10^6$ bits (100 errors minimum).

---

## 7. Empirical BER Look-Up Tables

### 7.1 Motivation

**Advantages over Analytical Formulas**:
- Captures impairments not in theory (non-linearities, I/Q imbalance)
- Faster evaluation than Monte Carlo for each query
- Allows non-parametric BER curves

### 7.2 LUT Construction

**Process**:
1. Run Monte Carlo simulations at SNR grid: $\{\gamma_1, \gamma_2, \ldots, \gamma_N\}$
2. Record BER estimates: $\{P_{b,1}, P_{b,2}, \ldots, P_{b,N}\}$
3. Store sorted pairs: $(\ gamma_i, P_{b,i})$ in increasing $\gamma$ order
4. Save LUT per modulation scheme

**Typical Grid**:
- SNR range: -5 dB to 30 dB
- Step size: 0.5-1 dB
- Finer grid near operating points (BER ≈ 10^{-3} to 10^{-5})

### 7.3 Interpolation Method

**Linear Interpolation in Log-Space**: Better numerical behavior for exponentially decreasing BER.

**Given Query SNR** $x$:

1. **Find Bracketing Entries**:
    - Floor: $(x_1, y_1)$ where $x_1 = \max\{\gamma_i : \gamma_i \leq x\}$
    - Ceiling: $(x_2, y_2)$ where $x_2 = \min\{\gamma_i : \gamma_i \geq x\}$

2. **Logarithmic Interpolation**:
   $$\log_{10}(y) = \log_{10}(y_1) + \frac{\log_{10}(y_2) - \log_{10}(y_1)}{x_2 - x_1}(x - x_1)$$

   $$y(x) = 10^{\log_{10}(y_1) + \frac{\log_{10}(y_2/y_1)}{x_2 - x_1}(x - x_1)} = y_1 \left(\frac{y_2}{y_1}\right)^{(x - x_1)/(x_2 - x_1)}$$

**Boundary Conditions**:
- If $x < x_1$ (below lowest SNR): return $y_1$ (floor BER)
- If $x > x_N$ (above highest SNR): return $y_N$ (ceiling BER, likely $\approx 10^{-12}$)

**Alternative: Spline Interpolation**: Cubic splines provide smoother curves but require more computation.

### 7.4 Error Analysis

**Interpolation Error** depends on:
- Grid spacing: Finer grid → lower error
- BER curvature: Exponential BER requires log-space interpolation
- SNR estimation noise: Interpolation error compounded by $\epsilon$ in $\hat{\gamma}$

**Rule of Thumb**: Grid spacing $\leq 1$ dB ensures interpolation error < 10% for typical exponential BER curves.

---

## 8. Performance Metrics and Trade-offs

### 8.1 Spectral Efficiency

**Definition**: Bits per second per Hertz.

$$\eta_{\text{SE}} = k \cdot R_s \cdot (1 - \text{PER})$$

Where:
- $k$ = bits per symbol
- $R_s$ = symbol rate (symbols/s)
- $1/R_s$ = symbol duration

**Ideal (no errors)**: $\eta_{\text{SE}} = k \cdot R_s$

**Practical**: Reduced by packet errors.

### 8.2 Energy Efficiency

**Energy per Bit**:
$$\frac{E_b}{N_0} = \frac{E_s}{k \cdot N_0} = \frac{\text{SNR}}{k}$$

**Shannon Limit**: Minimum $E_b/N_0$ for reliable communication:
$$\left(\frac{E_b}{N_0}\right)_{\min} = \ln(2) \approx -1.59 \text{ dB}$$

**Trade-off**: Higher-order modulation requires higher $E_b/N_0$ for same BER.

### 8.3 Latency

**Packet Transmission Time**:
$$T_{\text{tx}} = \frac{L}{k \cdot R_s}$$

**Retransmission Delay**: If PER is non-negligible, expected total time:
$$T_{\text{total}} = T_{\text{tx}} \cdot \frac{1}{1 - \text{PER}} = \frac{T_{\text{tx}}}{P_s}$$

**Adaptive Modulation Benefit**: Reduce latency by avoiding retransmissions.

### 8.4 Fairness and Robustness

**SNR Variation**: Adaptive modulation tracks channel changes.

**Estimation Error**: Robust selection requires margin (bias) to avoid aggressive modulation.

**Multiple Users**: Fairness achieved by orthogonal resource allocation (TDMA, OFDMA).

---

