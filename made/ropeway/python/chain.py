import th_tool as th

th.run("eval", "--output", "chain.svg", """cu.chain()
  .span(700)
  .rise(160)
  .length(750)
  .look('rope')
  .scene('valley')
  .cabins(3)
  .parabola()
  .svg()""")
