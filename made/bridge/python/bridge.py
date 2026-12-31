import th_tool as th

th.run("eval", "--output", "bridge.svg", """cu.suspension()
  .span(560)
  .sag(520)
  .svg()""")
