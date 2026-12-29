# The Math articles as Jupyter notebooks

Each notebook is an article of krm-demo.org that runs: Python (numpy, scipy) computes, and
[th-tool](https://github.com/krm-demo/core-utils/tree/main/th-tool#readme) of
[core-utils](https://github.com/krm-demo/core-utils) draws every surface, plot and formula, in the style of the
site's figures. GitHub shows a notebook with its saved outputs; in Colab, change a number and run the cell again.

| Article | Notebook | Colab |
| --- | --- | --- |
| [The area under the bell curve, through the volume of a bell](https://krm-demo.org/gauss-integral.en.html) | [gauss-integral.en.ipynb](gauss-integral.en.ipynb) | [![Open in Colab](https://colab.research.google.com/assets/colab-badge.svg)](https://colab.research.google.com/github/krm-demo/krm-demo-org-site/blob/main/notebooks/gauss-integral.en.ipynb) |
| [Площадь под гауссианой через объём колокола](https://krm-demo.org/gauss-integral.ru.html) | [gauss-integral.ru.ipynb](gauss-integral.ru.ipynb) | [![Open in Colab](https://colab.research.google.com/assets/colab-badge.svg)](https://colab.research.google.com/github/krm-demo/krm-demo-org-site/blob/main/notebooks/gauss-integral.ru.ipynb) |
| [DFT and FFT: Fourier for people in a hurry](https://krm-demo.org/fft.en.html) | [fft.en.ipynb](fft.en.ipynb) | [![Open in Colab](https://colab.research.google.com/assets/colab-badge.svg)](https://colab.research.google.com/github/krm-demo/krm-demo-org-site/blob/main/notebooks/fft.en.ipynb) |
| [ДПФ и БПФ: Фурье для тех, кому некогда](https://krm-demo.org/fft.ru.html) | [fft.ru.ipynb](fft.ru.ipynb) | [![Open in Colab](https://colab.research.google.com/assets/colab-badge.svg)](https://colab.research.google.com/github/krm-demo/krm-demo-org-site/blob/main/notebooks/fft.ru.ipynb) |
| [Chebyshev polynomials: cosines in disguise](https://krm-demo.org/chebyshev.en.html) | [chebyshev.en.ipynb](chebyshev.en.ipynb) | [![Open in Colab](https://colab.research.google.com/assets/colab-badge.svg)](https://colab.research.google.com/github/krm-demo/krm-demo-org-site/blob/main/notebooks/chebyshev.en.ipynb) |
| [Полиномы Чебышёва: переодетые косинусы](https://krm-demo.org/chebyshev.ru.html) | [chebyshev.ru.ipynb](chebyshev.ru.ipynb) | [![Open in Colab](https://colab.research.google.com/assets/colab-badge.svg)](https://colab.research.google.com/github/krm-demo/krm-demo-org-site/blob/main/notebooks/chebyshev.ru.ipynb) |

## Locally

```bash
python3 -m venv .venv && . .venv/bin/activate         # Python 3.11 or newer
pip install -r notebooks/requirements.txt jupyterlab  # th-tool from PyPI comes with its native binary
jupyter lab notebooks/
```

## Rules for a notebook

- `notebooks/<id>.<lang>.ipynb`, the same `<id>` as `docs/<id>.<lang>.md`; the article page then shows the links
  "Jupyter" and "Colab" next to "Markdown" (`scripts/Article.java`, `notebook()`).
- The first cell: the title, the link to the article and the "Open in Colab" badge of this very file. The last cell:
  the footer about th-tool and core-utils, the same text in every notebook of a language.
- Every figure is a code cell that computes in Python and draws with th-tool (`th.eval("cu.plotOf(p).svg()", ...)`,
  `cu.surfaceOf`, `cu.latex`); the helpers are in one cell near the top. The cell that prints the version of th-tool
  is tagged `unchecked`.
- The outputs are saved and reproducible (no timings, no dates, fixed seeds). After a change:

  ```bash
  python scripts/notebooks.py update notebooks/<id>.<lang>.ipynb   # run it, save the outputs, then commit
  ```

  The workflow [notebooks.yml](../.github/workflows/notebooks.yml) runs every notebook with `python scripts/notebooks.py check`:
  each cell must run, its outputs must be the saved ones byte for byte, and the first and the last cell must be as above.
- `requirements.txt` pins th-tool and everything the notebooks import.
