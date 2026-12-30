# Mathematical Notation Reference Book

Notation tends to vary by discipline and author and local definitions take the highest precedence. This document only provides references for this repository and context.

## Calculus and Fields

| Notation | Meaning |
| --- | --- |
| $\lim_{x\to a}f(x)=L$ | $f(x)$ approaches $L$ as $x$ approaches $a$; this does not require $f(a)=L$. |
| $f'(x)=df/dx$ | Derivative with respect to $x$. |
| $\partial f/\partial x$ | Partial derivative with other inputs held fixed. |
| $\nabla f$ | Gradient; vector of spatial partial derivatives. |
| $\int_a^b f(x)\,dx$ | Integral over $[a,b]$ with respect to $x$. |
| $\nabla^2 f$ | Laplacian; sum of second spatial derivatives. |
| $\dot{x}$ | Time derivative $dx/dt$. |

## Probability and Statistics

| Notation | Meaning |
| --- | --- |
| $P(A)$, $P(A\mid B)$ | Probability of $A$; probability of $A$ given $B$. |
| $\mathbb{E}[X]$, ${Var}(X)$ | Expectation and variance of random variable $X$. |
| $X\sim\mathcal{D}$ | $X$ has distribution $\mathcal{D}$. |
| i.i.d. | Independent and identically distributed. |

## Optimization and Growth

- $\max_x f(x)$ is the maximum value; $\arg\max_x f(x)$ is the input or set of inputs attaining it. $\sup$ is the least upper bound, which need not be attained.
- $O(g)$ and $\Omega(g)$ give eventual upper and lower bounds up to constants; $\Theta(g)$ gives both; $o(g)$ means the ratio to $g$ tends to zero.
- $f\sim g$ often means $f/g\to1$; in probability, $X\sim\mathcal{D}$ means distribution. Context distinguishes them.
