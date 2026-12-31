import th_tool as th

th.run("eval", "--output", "bridge.svg", """cu.cableStayed()
  .span(1120)
  .stays('fan', 12)
  .svg()""")
