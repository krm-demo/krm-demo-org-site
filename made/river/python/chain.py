import th_tool as th

th.run("eval", "--output", "chain.svg", """cu.chain()
  .span(68)
  .rise(4)
  .length(73)
  .look('rope')
  .scene('river')
  .svg()""")
