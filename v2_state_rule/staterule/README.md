# StateRule

> **Project Status: Under Development.**

StateRule is the Java implementation module for V2's study of deterministic agents with ordered local rules on a two-state 2D lattice. Rules receive an agent and its occupied cell and return a requested outcome. The world applies the first effective outcome and processes agents in the order they were initialized, with immediate shared-cell writes.
