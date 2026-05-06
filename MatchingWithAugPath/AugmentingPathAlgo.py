class AugmentingPath:
    # Dividing it into 2 graphs because of labeling is same for A and B
    # Otherwise we will need some variable to define each vertices's set
    # Alternating between 2 graphs
    inputList = {}
    matchedListA = []
    matchedListB = []
    parentA = []
    parentB = []
    directedA = {}
    directedB = {}
    markedA = []
    markedB = []

    def __init__(self, filePath):
        file = open(filePath)
        lines = file.readlines()
        self.lengthA, self.lengthB = map(int, lines[0].split())
        for line in lines[1:]:
            a, bs = line.split(":")
            a = int(a)
            bs = list(map(int, bs.split()))
            self.inputList[a] = bs
        # Creating matchedLists according to both sets of Bipartite Graph
        # It will help with matching logic
        # Each index is same with corresponding node values
        # It will give better understanding
        self.matchedListA = [0] * (self.lengthA + 1)
        self.matchedListB = [0] * (self.lengthB + 1)

    def changeMatch(self, a, b):
        # Correct Augmenting path always gives us free A (also gives free B only at the end)
        # Middle of the array
        # Ensuring that A will be always free
        if self.matchedListB[b] != 0:
            self.matchedListA[self.matchedListB[b]] = 0
        # Change matchings
        self.matchedListA[a] = b
        self.matchedListB[b] = a

    # Finding Path in recursive way
    def getPath(self):
        last = self.parentA[0]
        if last == 0:
            return []
        path = self.getPathB(last)
        return path

    # Again dividing recursion into 2
    def getPathA(self, a):
        parent = self.parentA[a]
        if parent == 0:
            return [a]
        path = self.getPathB(parent)
        path.append(a)
        return path

    def getPathB(self, b):
        parent = self.parentB[b]
        path = self.getPathA(parent)
        path.append(b)
        return path
    
    # Flipping path where even index always A and odd index is always B
    def flipPath(self, path):
        for i in range(0, len(path), 2):
            self.changeMatch(path[i], path[i+1])

    def createGraph(self):
        # Dividing into 2 graphs
        # It is our s and t
        self.directedA[0] = []
        self.directedB[0] = []
        # Markings for DFS
        self.markedA = [0] * (self.lengthA + 1)
        self.markedB = [0] * (self.lengthB + 1)
        # Parents also divided into 2
        self.parentA = [0] * (self.lengthA + 1)
        self.parentB = [0] * (self.lengthB + 1)
        # Directing S to A's and B's to T
        for i in range(1, self.lengthA + 1):
            self.directedA[i] = []
            if self.matchedListA[i] == 0:
                self.directedB[0].append(i)
        for i in range(1, self.lengthB + 1):
            self.directedB[i] = []
            if self.matchedListB[i] == 0:
                self.directedB[i].append(0)
        
        # Directing if not matched A to B
        # And if matched B to A
        for a in self.inputList:
            for b in self.inputList[a]:
                if self.matchedListA[a] != b:
                    self.directedA[a].append(b)
                else:
                    self.directedB[b].append(a)
    
    # Recursive DFS divided into 2
    # If path exists it will return true and ends
    def dfs(self):
        self.markedB[0] = 1
        for a in self.directedB[0]:
            if not self.markedA[a]:
                self.markedA[a] = 1
                self.parentA[a] = 0
                if self.dfsA(a):
                    return 1
        return 0
    
    def dfsA(self, a):
        if a == 0:
            return 1
        for b in self.directedA[a]:
            if not self.markedB[b]:
                self.markedB[b] = 1
                self.parentB[b] = a
                if self.dfsB(b):
                    return 1
        return 0

    def dfsB(self, b):
        for a in self.directedB[b]:
            if not self.markedA[a]:
                self.markedA[a] = 1
                self.parentA[a] = b
                if self.dfsA(a):
                    return 1
        return 0
    
    # Main part we algo is running until no path exists
    def augPath(self):
        while True:
            self.createGraph()
            if not self.dfs():
                break
            path = self.getPath()
            self.flipPath(path)
        return self.matchedListA
    
    # Just for printing
    def solve(self):
        matchedList = self.augPath()
        j = 1
        print("Output:")
        for i in range(1, len(matchedList)):
            if matchedList[i] != 0:
                print(i, matchedList[i])
            else:
                j += 1
        if j == len(matchedList):
            print("No Path Found!")
    

algo = AugmentingPath('Test3.g')
algo.solve()