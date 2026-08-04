#!/usr/bin/env python3
"""
group_anagrams_cli.py

A command-line tool for grouping anagrams together.

Usage:
    python3 group_anagrams_cli.py example
        This runs the exact scenario from the original problem statement, demonstrating
    python3 group_anagrams_cli.py input
        This prompts the user to enter a list of words (comma or space separated) and
        outputs the grouped anagrams.
    python3 group_anagrams_cli.py input --words eat tea tan ate nat bat
        This performs the same grouping as above, but takes the words directly from the command line.
    python3 group_anagrams_cli.py test
        This runs the automated test suite to verify correctness of the implementation.
    python3 group_anagrams_cli.py test -v
        This runs the test suite with verbose output, showing details of each test case.
"""

import argparse
import sys
import unittest
from collections import defaultdict
from typing import List


# --------------------------------------------------------------------------
# Core algorithm
# --------------------------------------------------------------------------

def groupAnagrams(strs: List[str]) -> List[List[str]]:
    """
    Group a list of strings into lists of anagrams.

    Each string is reduced to a 26-length letter-frequency tuple, which is
    used as a dictionary key. Using defaultdict(list) allows us to collect 
    all strings with the same key into a list.

    Conversts all input strings to lowercase a-z letters. Empty strings
    are grouped together under the all-zero key.
    """
    groups = defaultdict(list)
    for s in strs:
        s = s.lower() # Normalize to lowercase
        count = [0] * 26
        for ch in s:
            count[ord(ch) - ord('a')] += 1
        key = tuple(count)
        groups[key].append(s)
    return list(groups.values())


# --------------------------------------------------------------------------
# Subcommand: example
# --------------------------------------------------------------------------

def run_example() -> None:
    """Demonstrate the exact scenario from the original problem statement."""
    sample = ["eat", "tea", "tan", "ate", "nat", "bat"]
    result = groupAnagrams(sample)

    print("Example scenario")
    print("-----------------")
    print(f"Input:  {sample}")
    print(f"Output: {result}")


# --------------------------------------------------------------------------
# Subcommand: input
# --------------------------------------------------------------------------

def run_input(words: List[str] = None) -> None:
    """
    Group anagrams from user-supplied words.

    If `words` is provided (e.g. via --words on the command line), use it
    directly. Otherwise, prompt interactively for a comma or space
    separated list of words.
    """
    if words:
        strs = words
    else:
        raw = input(
            "Enter words separated by spaces or commas "
            "(e.g. eat, tea, tan, ate, nat, bat): "
        )
        # Support both comma-separated and space-separated input.
        raw = raw.replace(",", " ")
        strs = [w.strip() for w in raw.split() if w.strip()]

    if not strs:
        print("No words entered. Exiting.")
        return

    # Validate: warn about non-lowercase-alpha input, since the algorithm
    # assumes a-z only.
    invalid = [w for w in strs if not w.isalpha() or not w.islower()]
    if invalid:
        print(
            f"Warning: these entries aren't purely lowercase letters and "
            f"may produce incorrect groupings: {invalid}"
        )

    result = groupAnagrams(strs)

    print(f"\nInput:  {strs}")
    print(f"Output: {result}")


# --------------------------------------------------------------------------
# Subcommand: test
# --------------------------------------------------------------------------

class GroupAnagramsTests(unittest.TestCase):
    def _assert_groups_equal(self, actual, expected):
        """
        Compare groupings ignoring group order and element order within
        groups, since dict iteration order and input order can vary.
        """
        actual_sets = sorted(sorted(group) for group in actual)
        expected_sets = sorted(sorted(group) for group in expected)
        self.assertEqual(actual_sets, expected_sets)

    def test_problem_example(self):
        strs = ["eat", "tea", "tan", "ate", "nat", "bat"]
        expected = [["eat", "tea", "ate"], ["tan", "nat"], ["bat"]]
        self._assert_groups_equal(groupAnagrams(strs), expected)

    def test_empty_list(self):
        self.assertEqual(groupAnagrams([]), [])

    def test_single_word(self):
        self._assert_groups_equal(groupAnagrams(["abc"]), [["abc"]])

    def test_no_anagrams(self):
        strs = ["cat", "dog", "fish"]
        expected = [["cat"], ["dog"], ["fish"]]
        self._assert_groups_equal(groupAnagrams(strs), expected)

    def test_all_same_word(self):
        strs = ["aaa", "aaa", "aaa"]
        expected = [["aaa", "aaa", "aaa"]]
        self._assert_groups_equal(groupAnagrams(strs), expected)

    def test_empty_strings(self):
        # Empty strings are anagrams of each other (all-zero key).
        strs = ["", "", "a"]
        expected = [["", ""], ["a"]]
        self._assert_groups_equal(groupAnagrams(strs), expected)

    def test_case_and_order_independence_of_grouping(self):
        strs = ["listen", "silent", "enlist", "google", "gogole"]
        expected = [["listen", "silent", "enlist"], ["google", "gogole"]]
        self._assert_groups_equal(groupAnagrams(strs), expected)

    def test_large_input_performance_sanity(self):
        # Not a strict timing test (timing tests are flaky in CI), just a
        # sanity check that a large input runs and returns correct counts.
        import itertools
        import string

        base_words = ["".join(p) for p in itertools.permutations("abcde")]
        strs = base_words * 20  # 2400 words, all anagrams of one another
        result = groupAnagrams(strs)
        self.assertEqual(len(result), 1)
        self.assertEqual(len(result[0]), len(strs))


def run_tests(verbose: bool) -> int:
    """Run the unittest suite and return an exit code (0 = success)."""
    loader = unittest.TestLoader()
    suite = loader.loadTestsFromTestCase(GroupAnagramsTests)
    runner = unittest.TextTestRunner(verbosity=2 if verbose else 1)
    result = runner.run(suite)
    return 0 if result.wasSuccessful() else 1


# --------------------------------------------------------------------------
# CLI entry point
# --------------------------------------------------------------------------

def build_parser() -> argparse.ArgumentParser:
    parser = argparse.ArgumentParser(
        prog="group_anagrams_cli.py",
        description="Group anagrams together.",
    )
    subparsers = parser.add_subparsers(dest="command", required=True)

    subparsers.add_parser(
        "example",
        help="Run the demo scenario from the problem statement.",
    )

    input_parser = subparsers.add_parser(
        "input",
        help="Group anagrams from your own words (interactive or via --words).",
    )
    input_parser.add_argument(
        "--words",
        nargs="+",
        metavar="WORD",
        help="Words to group, e.g. --words eat tea tan ate nat bat. "
             "If omitted, you'll be prompted interactively.",
    )

    test_parser = subparsers.add_parser(
        "test",
        help="Run the automated test suite.",
    )
    test_parser.add_argument(
        "-v", "--verbose",
        action="store_true",
        help="Show verbose test output.",
    )

    return parser


def main() -> None:
    parser = build_parser()
    args = parser.parse_args()

    if args.command == "example":
        run_example()
    elif args.command == "input":
        run_input(words=args.words)
    elif args.command == "test":
        exit_code = run_tests(verbose=args.verbose)
        sys.exit(exit_code)


if __name__ == "__main__":
    main()