import th_tool as th

th.run("eval", "--output", "globe.svg", """cu.globe()
  .fromOrbit('2027-06-21')
  .transparent(0.5)
  .tropics()
  .rollingTube()
  .spin()""")
