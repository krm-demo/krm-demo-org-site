# How the articles link to each other

[← README](README.md)

<!-- Written by scripts/article_graph.py: change the script, not this file. -->

The 17 articles of https://krm-demo.org, from their sources in [`docs/`](docs). A frame is a category of the home page,
an arrow goes from the article that has the link to the article it opens, and a double arrow means that both link to
each other. A click on an article opens its source.

This page is written by [`scripts/article_graph.py`](scripts/article_graph.py). After a change of links, titles or
articles, run it and commit the result: `python3 scripts/article_graph.py`.

## Links in the text

```mermaid
flowchart TB
  subgraph projects["Projects"]
    crud_benchmark["What does the cruiser Aurora dream of?"]
    th_tool_native["The Holy Grail and th-tool"]
  end
  subgraph math["Math"]
    chebyshev["Chebyshev polynomials"]
    fft["DFT and FFT"]
    sampling["How many dots for the Earth"]
    torricelli["The shortest road"]
    gauss_integral["The area under the bell curve"]
    golden_frogs["Frogs and sunflowers"]
    golden_fields["Golden points and rough surfaces"]
    ropes["Rope and pegs"]
    hanging_chain["The hanging chain and bridges"]
  end
  subgraph it["IT"]
    page_refresh["Noticing a new version"]
    visit_counter["Counting visits"]
    visitors["Who drops by at night"]
    jackson_vs_jq["How Jackson beat jq"]
    turnkey_site["A turnkey site for a friend"]
  end
  subgraph trips["Trips"]
    mallorca_2026["Mallorca by catamaran"]
  end
  math ~~~ it
  it ~~~ trips
  chebyshev <--> fft
  fft <--> sampling
  fft <--> gauss_integral
  sampling --> chebyshev
  torricelli <--> ropes
  golden_frogs --> torricelli
  golden_frogs <--> golden_fields
  golden_frogs <--> ropes
  golden_fields --> fft
  golden_fields --> sampling
  ropes <--> hanging_chain
  page_refresh <--> visit_counter
  visitors --> page_refresh
  visitors --> visit_counter
  turnkey_site --> visit_counter
  crud_benchmark --> golden_frogs
  crud_benchmark --> golden_fields
  style projects fill:none,stroke:#16a34a,stroke-width:2px
  style math fill:none,stroke:#3b82f6,stroke-width:2px
  style it fill:none,stroke:#d97706,stroke-width:2px
  style trips fill:none,stroke:#0d9488,stroke-width:2px
  click chebyshev href "https://github.com/krm-demo/krm-demo-org-site/blob/main/docs/chebyshev.en.md" _blank
  click fft href "https://github.com/krm-demo/krm-demo-org-site/blob/main/docs/fft.en.md" _blank
  click sampling href "https://github.com/krm-demo/krm-demo-org-site/blob/main/docs/sampling.en.md" _blank
  click torricelli href "https://github.com/krm-demo/krm-demo-org-site/blob/main/docs/torricelli.en.md" _blank
  click gauss_integral href "https://github.com/krm-demo/krm-demo-org-site/blob/main/docs/gauss-integral.en.md" _blank
  click golden_frogs href "https://github.com/krm-demo/krm-demo-org-site/blob/main/docs/golden-frogs.en.md" _blank
  click golden_fields href "https://github.com/krm-demo/krm-demo-org-site/blob/main/docs/golden-fields.en.md" _blank
  click ropes href "https://github.com/krm-demo/krm-demo-org-site/blob/main/docs/ropes.en.md" _blank
  click hanging_chain href "https://github.com/krm-demo/krm-demo-org-site/blob/main/docs/hanging-chain.en.md" _blank
  click page_refresh href "https://github.com/krm-demo/krm-demo-org-site/blob/main/docs/page-refresh.md" _blank
  click visit_counter href "https://github.com/krm-demo/krm-demo-org-site/blob/main/docs/visit-counter.md" _blank
  click visitors href "https://github.com/krm-demo/krm-demo-org-site/blob/main/docs/visitors.en.md" _blank
  click jackson_vs_jq href "https://github.com/krm-demo/krm-demo-org-site/blob/main/docs/jackson-vs-jq.en.md" _blank
  click turnkey_site href "https://github.com/krm-demo/krm-demo-org-site/blob/main/docs/turnkey-site.en.md" _blank
  click crud_benchmark href "https://github.com/krm-demo/krm-demo-org-site/blob/main/docs/crud-benchmark.en.md" _blank
  click th_tool_native href "https://github.com/krm-demo/krm-demo-org-site/blob/main/docs/th-tool-native.en.md" _blank
  click mallorca_2026 href "https://github.com/krm-demo/krm-demo-org-site/blob/main/docs/mallorca-2026.en.md" _blank
```

## "Read next" under the articles

The two to four articles that the profile `docs/<id>.json` names in `related`.

```mermaid
flowchart TB
  subgraph math["Math"]
    chebyshev["Chebyshev polynomials"]
    fft["DFT and FFT"]
    sampling["How many dots for the Earth"]
    torricelli["The shortest road"]
    gauss_integral["The area under the bell curve"]
    golden_frogs["Frogs and sunflowers"]
    golden_fields["Golden points and rough surfaces"]
    ropes["Rope and pegs"]
    hanging_chain["The hanging chain and bridges"]
  end
  subgraph projects["Projects"]
    crud_benchmark["What does the cruiser Aurora dream of?"]
    th_tool_native["The Holy Grail and th-tool"]
  end
  subgraph it["IT"]
    page_refresh["Noticing a new version"]
    visit_counter["Counting visits"]
    visitors["Who drops by at night"]
    jackson_vs_jq["How Jackson beat jq"]
    turnkey_site["A turnkey site for a friend"]
  end
  subgraph trips["Trips"]
    mallorca_2026["Mallorca by catamaran"]
  end
  math ~~~ projects
  it ~~~ trips
  chebyshev <--> fft
  chebyshev <--> sampling
  chebyshev <--> gauss_integral
  fft <--> sampling
  fft <--> gauss_integral
  sampling <--> golden_fields
  torricelli --> chebyshev
  torricelli --> sampling
  torricelli <--> golden_frogs
  torricelli <--> ropes
  gauss_integral --> golden_fields
  golden_frogs --> sampling
  golden_frogs <--> golden_fields
  golden_frogs <--> ropes
  golden_fields --> fft
  ropes <--> hanging_chain
  hanging_chain --> torricelli
  hanging_chain --> gauss_integral
  page_refresh <--> visit_counter
  page_refresh <--> visitors
  page_refresh <--> turnkey_site
  visit_counter <--> visitors
  visit_counter <--> turnkey_site
  visitors <--> turnkey_site
  jackson_vs_jq <--> crud_benchmark
  jackson_vs_jq <--> th_tool_native
  crud_benchmark --> turnkey_site
  crud_benchmark <--> th_tool_native
  style math fill:none,stroke:#3b82f6,stroke-width:2px
  style projects fill:none,stroke:#16a34a,stroke-width:2px
  style it fill:none,stroke:#d97706,stroke-width:2px
  style trips fill:none,stroke:#0d9488,stroke-width:2px
  click chebyshev href "https://github.com/krm-demo/krm-demo-org-site/blob/main/docs/chebyshev.en.md" _blank
  click fft href "https://github.com/krm-demo/krm-demo-org-site/blob/main/docs/fft.en.md" _blank
  click sampling href "https://github.com/krm-demo/krm-demo-org-site/blob/main/docs/sampling.en.md" _blank
  click torricelli href "https://github.com/krm-demo/krm-demo-org-site/blob/main/docs/torricelli.en.md" _blank
  click gauss_integral href "https://github.com/krm-demo/krm-demo-org-site/blob/main/docs/gauss-integral.en.md" _blank
  click golden_frogs href "https://github.com/krm-demo/krm-demo-org-site/blob/main/docs/golden-frogs.en.md" _blank
  click golden_fields href "https://github.com/krm-demo/krm-demo-org-site/blob/main/docs/golden-fields.en.md" _blank
  click ropes href "https://github.com/krm-demo/krm-demo-org-site/blob/main/docs/ropes.en.md" _blank
  click hanging_chain href "https://github.com/krm-demo/krm-demo-org-site/blob/main/docs/hanging-chain.en.md" _blank
  click page_refresh href "https://github.com/krm-demo/krm-demo-org-site/blob/main/docs/page-refresh.md" _blank
  click visit_counter href "https://github.com/krm-demo/krm-demo-org-site/blob/main/docs/visit-counter.md" _blank
  click visitors href "https://github.com/krm-demo/krm-demo-org-site/blob/main/docs/visitors.en.md" _blank
  click jackson_vs_jq href "https://github.com/krm-demo/krm-demo-org-site/blob/main/docs/jackson-vs-jq.en.md" _blank
  click turnkey_site href "https://github.com/krm-demo/krm-demo-org-site/blob/main/docs/turnkey-site.en.md" _blank
  click crud_benchmark href "https://github.com/krm-demo/krm-demo-org-site/blob/main/docs/crud-benchmark.en.md" _blank
  click th_tool_native href "https://github.com/krm-demo/krm-demo-org-site/blob/main/docs/th-tool-native.en.md" _blank
  click mallorca_2026 href "https://github.com/krm-demo/krm-demo-org-site/blob/main/docs/mallorca-2026.en.md" _blank
```

## The same as a table

| Article | Read | Its text links to | Linked from the text of | Read next |
|---|---|---|---|---|
| Chebyshev polynomials | [en](docs/chebyshev.en.md) · [ru](docs/chebyshev.ru.md) | DFT and FFT | DFT and FFT, How many dots for the Earth | DFT and FFT, How many dots for the Earth, The area under the bell curve |
| DFT and FFT | [en](docs/fft.en.md) · [ru](docs/fft.ru.md) | Chebyshev polynomials, How many dots for the Earth, The area under the bell curve | Chebyshev polynomials, How many dots for the Earth, The area under the bell curve, Golden points and rough surfaces | Chebyshev polynomials, How many dots for the Earth, The area under the bell curve |
| How many dots for the Earth | [en](docs/sampling.en.md) · [ru](docs/sampling.ru.md) | Chebyshev polynomials, DFT and FFT | DFT and FFT, Golden points and rough surfaces | Chebyshev polynomials, DFT and FFT, Golden points and rough surfaces |
| The shortest road | [en](docs/torricelli.en.md) · [ru](docs/torricelli.ru.md) | Rope and pegs | Frogs and sunflowers, Rope and pegs | Chebyshev polynomials, How many dots for the Earth, Frogs and sunflowers, Rope and pegs |
| The area under the bell curve | [en](docs/gauss-integral.en.md) · [ru](docs/gauss-integral.ru.md) | DFT and FFT | DFT and FFT | Chebyshev polynomials, DFT and FFT, Golden points and rough surfaces |
| Frogs and sunflowers | [en](docs/golden-frogs.en.md) · [ru](docs/golden-frogs.ru.md) | The shortest road, Golden points and rough surfaces, Rope and pegs | Golden points and rough surfaces, Rope and pegs, What does the cruiser Aurora dream of? | How many dots for the Earth, The shortest road, Golden points and rough surfaces, Rope and pegs |
| Golden points and rough surfaces | [en](docs/golden-fields.en.md) · [ru](docs/golden-fields.ru.md) | DFT and FFT, How many dots for the Earth, Frogs and sunflowers | Frogs and sunflowers, What does the cruiser Aurora dream of? | DFT and FFT, How many dots for the Earth, Frogs and sunflowers |
| Rope and pegs | [en](docs/ropes.en.md) · [ru](docs/ropes.ru.md) | The shortest road, Frogs and sunflowers, The hanging chain and bridges | The shortest road, Frogs and sunflowers, The hanging chain and bridges | The shortest road, Frogs and sunflowers, The hanging chain and bridges |
| The hanging chain and bridges | [en](docs/hanging-chain.en.md) · [ru](docs/hanging-chain.ru.md) | Rope and pegs | Rope and pegs | The shortest road, The area under the bell curve, Rope and pegs |
| Noticing a new version | [en](docs/page-refresh.md) | Counting visits | Counting visits, Who drops by at night | Counting visits, Who drops by at night, A turnkey site for a friend |
| Counting visits | [en](docs/visit-counter.md) | Noticing a new version | Noticing a new version, Who drops by at night, A turnkey site for a friend | Noticing a new version, Who drops by at night, A turnkey site for a friend |
| Who drops by at night | [en](docs/visitors.en.md) · [ru](docs/visitors.ru.md) | Noticing a new version, Counting visits | – | Noticing a new version, Counting visits, A turnkey site for a friend |
| How Jackson beat jq | [en](docs/jackson-vs-jq.en.md) · [ru](docs/jackson-vs-jq.ru.md) | – | – | What does the cruiser Aurora dream of?, The Holy Grail and th-tool |
| A turnkey site for a friend | [en](docs/turnkey-site.en.md) · [ru](docs/turnkey-site.ru.md) | Counting visits | – | Noticing a new version, Counting visits, Who drops by at night |
| What does the cruiser Aurora dream of? | [en](docs/crud-benchmark.en.md) · [ru](docs/crud-benchmark.ru.md) | Frogs and sunflowers, Golden points and rough surfaces | – | How Jackson beat jq, A turnkey site for a friend, The Holy Grail and th-tool |
| The Holy Grail and th-tool | [en](docs/th-tool-native.en.md) · [ru](docs/th-tool-native.ru.md) | – | – | How Jackson beat jq, What does the cruiser Aurora dream of? |
| Mallorca by catamaran | [en](docs/mallorca-2026.en.md) · [ru](docs/mallorca-2026.ru.md) | – | – | – |
