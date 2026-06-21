print("K S VISHNU VARDHAN")
print("Reg No : 23MIS0585")

from itertools import permutations

letters = ('S','E','N','D','M','O','R','Y')
digits = range(10)

def is_valid(assignment):
    if assignment['S'] == 0 or assignment['M'] == 0:
        return False
    
    send = 1000*assignment['S'] + 100*assignment['E'] + 10*assignment['N'] + assignment['D']
    more = 1000*assignment['M'] + 100*assignment['O'] + 10*assignment['R'] + assignment['E']
    money = 10000*assignment['M'] + 1000*assignment['O'] + 100*assignment['N'] + 10*assignment['E'] + assignment['Y']
    
    return send + more == money

def backtracking():
    for perm in permutations(digits, len(letters)):
        assignment = dict(zip(letters, perm))
        if is_valid(assignment):
            return assignment
    return None

solution = backtracking()

if solution:
    print("Solution Found:")
    for k,v in solution.items():
        print(k, "=", v)
else:
    print("No Solution Found")