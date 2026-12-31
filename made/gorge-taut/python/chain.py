import th_tool as th

th.run("eval", "--output", "chain.svg", """cu.chain()
  .span(28)
  .rise(10)
  .length(29.75)
  .look('chain')
  .scene('gorge')
  .links(41)
  .svg()""")
