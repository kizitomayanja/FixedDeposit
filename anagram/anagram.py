from collections import defaultdict
from typing import List

def groupAnagrams(strs: List[str]) -> List[List[str]]:
    groups = defaultdict(list)
    for s in strs:
        # Character-count key instead of sorted string
        count = [0] * 26
        for ch in s:
            count[ord(ch) - ord('a')] += 1
        key = tuple(count)
        groups[key].append(s)
    return list(groups.values())

groupAnagrams(["eat", "tea", "tan", "ate", "nat", "bat"])
# -> [['eat', 'tea', 'ate'], ['tan', 'nat'], ['bat']]