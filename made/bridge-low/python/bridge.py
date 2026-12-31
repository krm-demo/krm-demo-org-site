import th_tool as th

th.run("eval", "--output", "bridge.svg", """cu.suspension()
  .span(1360)
  .sag(100)
  .parabola()
  .svg()""")
