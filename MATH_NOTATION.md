# Mathematical Notation Reference Book

Notation tends to vary by discipline and author. Local definitions take the highest precedence.

## Basic Notation

| Expression | Meaning |
| --- | --- |
| $x\in A$, $x\notin A$ | $x$ is, or is not, an element of $A$. |
| $A\subseteq B$ | Every element of $A$ is in $B$. |
| $A\cup B$, $A\cap B$, $A\setminus B$ | Union, intersection, and set difference. |
| $[a,b]$, $(a,b)$ | Intervals including or excluding endpoints. |
| $\mathbb{Z}$, $\mathbb{R}$, $\mathbb{R}^n$ | Integers, real numbers, and real-valued $n$-vectors. |
| $|x|$, $|A|$, $\|v\|$ | Absolute value, finite set size, and vector norm. |
| $=$, $:=$, $\approx$, $\neq$ | Equality, definition, approximation, and inequality. |
| $<$, $>$, $\leq$, $\geq$ | Strict and inclusive comparisons. |
| $\forall x$, $\exists x$ | For every $x$; there exists an $x$. |
| $\neg P$, $P\land Q$, $P\lor Q$ | Not, and, or. Mathematical or is inclusive. |
| $P\Rightarrow Q$, $P\Leftrightarrow Q$ | Implication; equivalence in both directions. |
| $\mathbf{1}\{P\}$ | 1 when $P$ is true, otherwise 0. |
| $f:X\to Y$, $f(x)$ | Function from domain $X$ to codomain $Y$; value at $x$. |
| $(g\circ f)(x)=g(f(x))$ | Apply $f$, then $g$. |
| $A^T$, $A^{-1}$ | Matrix transpose and inverse, when defined. |
| $a^{-1}$ | Reciprocal $1/a$; superscript meanings depend on object and context. |

## Indices and operators

- $x_t$ selects a sequence value; $A_t(x)$ indexes a field by time $t$ and position $x$; $t+1$ denotes the next step.
- $\hat{x}$, $\tilde{x}$, $\bar{x}$, and $x'$ commonly denote estimates, transformed values, averages, and derivatives or variants. Definitions are local.
- $\sum_{k=1}^{n}a_k$ adds indexed terms; $\prod_{k=1}^{n}a_k$ multiplies them. An index under a sum is a dummy index.
- $\bar{x}=n^{-1}\sum_{k=1}^{n}x_k$ is the arithmetic mean. $\Delta x$ commonly denotes a finite change.
- $\mathbf{u}\cdot\mathbf{v}=\sum_i u_iv_i$ is the dot product. $A_{ij}$ denotes matrix entry $(i,j)$.

## Calculus and fields

| Notation | Meaning |
| --- | --- |
| $\lim_{x\to a}f(x)=L$ | $f(x)$ approaches $L$ as $x$ approaches $a$; this does not require $f(a)=L$. |
| $f'(x)=df/dx$ | Derivative with respect to $x$. |
| $\partial f/\partial x$ | Partial derivative with other inputs held fixed. |
| $\nabla f$ | Gradient; vector of spatial partial derivatives. |
| $\int_a^b f(x)\,dx$ | Integral over $[a,b]$ with respect to $x$. |
| $\nabla^2 f$ | Laplacian; sum of second spatial derivatives. |
| $\dot{x}$ | Time derivative $dx/dt$. |

## Probability and statistics

| Notation | Meaning |
| --- | --- |
| $P(A)$, $P(A\mid B)$ | Probability of $A$; probability of $A$ given $B$. |
| $\mathbb{E}[X]$, $\operatorname{Var}(X)$ | Expectation and variance of random variable $X$. |
| $X\sim\mathcal{D}$ | $X$ has distribution $\mathcal{D}$. |
| i.i.d. | Independent and identically distributed. |

## Optimization and growth

- $\max_x f(x)$ is the maximum value; $\arg\max_x f(x)$ is the input or set of inputs attaining it. $\sup$ is the least upper bound, which need not be attained.
- $O(g)$ and $\Omega(g)$ give eventual upper and lower bounds up to constants; $\Theta(g)$ gives both; $o(g)$ means the ratio to $g$ tends to zero.
- $f\sim g$ often means $f/g\to1$; in probability, $X\sim\mathcal{D}$ means distribution. Context distinguishes them.

## Conway resource model notation

| Symbol | Meaning |
| --- | --- |
| $\Omega$, $x\in\Omega$ | Simulated domain and one site in it. |
| $A_t(x)\in\{0,1\}$ | Activity at site $x$ and time $t$. |
| $E_t(x)$, $\tilde{E}_t(x)$ | Substrate energy before and after diffusion. |
| $\widehat{A}_{t+1}(x)$ | Conway candidate before resource gating. |
| $S_t(x)\in\{0,1\}$ | Accepted activity after the resource check. |
| $H_t$ | Cumulative dissipation through time $t$. |
| $c$, $\gamma$, $\kappa$, $i_t(x)$ | Maintenance cost, birth threshold factor, diffusion coefficient, and external influx. |

For this model, the update order is diffusion, Conway candidate evaluation and energy gating, local cost deduction, then injection. A Conway-preserved cell passes the energy gate only if its post-diffusion energy exceeds $c$; a birth candidate must exceed $\gamma c$.
