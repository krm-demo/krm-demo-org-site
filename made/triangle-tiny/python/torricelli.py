import th_tool as th

print(th.eval("""cu.steiner({{0, 0}, {0.00000005, 0}, {0.000000032, 0.000000024}})""").text)
