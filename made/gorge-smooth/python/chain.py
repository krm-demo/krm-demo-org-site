import th_tool as th

th.run("eval", "--output", "chain.svg", """cu.chain()
  .span(28)
  .rise(0)
  .length(37)
  .look('chain')
  .scene('gorge')
  .svg()""")
