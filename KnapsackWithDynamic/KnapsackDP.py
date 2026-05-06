import math
import numpy as np
import pandas as pd

class Item:
    def __init__(self, index, weight, profit):
        self.index = index
        self.weight = weight
        self.profit = profit

def Algo(filename):
    f = open(filename, 'r')
    epsilon = float(f.readline().strip())
    n, capacity = map(int, f.readline().split())
    items = {}
    for i in range(n):
        index, weight, profit = map(int, f.readline().split())
        items[i+1] = Item(index, weight, profit)

    max_profit = max(items[i].profit for i in items)
    # Calculating K
    k = (max_profit * epsilon) / n

    # Scaling profits
    scaled_items = {}
    for i in items:
        item = items[i]
        rounded_profit = math.floor(item.profit / k)
        scaled_items[item.index] = Item(item.index, item.weight, rounded_profit)

    print("Rounded Problem Instance:")
    for i in scaled_items:
        print(f"Item {scaled_items[i].index} weight {scaled_items[i].weight} rounded profit {scaled_items[i].profit}")

    # Initializing Table and putting values to first row
    max_scaled_profit = max(scaled_items[i].profit for i in scaled_items)
    nProf = n * max_scaled_profit
    A = [[math.inf] * (nProf + 1) for _ in range(n + 1)]
    for p in range(nProf + 1):
        A[0][p] = p
    # Set up base case for item 1
    A[1][scaled_items[1].profit] = scaled_items[1].weight
    A[1][0] = 0

    # Process the rest of the items
    for i in range(2, n + 1):
        for p in range(0, nProf + 1):
            if scaled_items[i].profit > p:
                A[i][p] = A[i - 1][p]
            else:
                A[i][p] = min(A[i - 1][p], A[i - 1][p - scaled_items[i].profit] + scaled_items[i].weight)

    df = pd.DataFrame(A[1:], index=range(1, n + 1), columns=A[0])
    df.to_excel('DPTable.xlsx')
    # Printing DP Table and it also saved in excel sheet
    print("Dynamic Programming Table:")
    print(df)

    max_profit = 0
    max_row, max_col = 0, 0

    # Finding most profitable solution
    for col in range(nProf + 1):
        if A[n][col] <= capacity and col > max_profit:
            max_profit = col
            max_row, max_col = n, col

    selected_items = []
    row = max_row
    col = max_col
    total_weight = 0

    # Backtrack to find which items are selected
    while row > 0 and col > 0:
        # Case for last row
        if row == 1 and scaled_items[row].profit == col:
            selected_items.append(row)
            total_weight += scaled_items[row].weight
            col -= scaled_items[row].profit
        if A[row][col] != A[row - 1][col]:  
            selected_items.append(row)
            total_weight += scaled_items[row].weight
            col -= scaled_items[row].profit
        row -= 1


    total_profit = 0
    selected_items.reverse()
    print(f"Selected Items: {selected_items}")
    print(f"Total weight: {total_weight}")
    for i in selected_items:
        total_profit += items[i].profit
    print(f"Total profit: {total_profit}")

# Call the function
Algo("Samplefile.txt")
# Group members
print("Group members:\n Raiymbek Zhanuzak\n Akerke Madiyarova\n Yedige Mussabayev\n Altynkhan Imash\n Atilla Kenebay")