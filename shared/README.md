# Shared Experiment Structures

This directory contains framework-neutral structures used across experiment versions.

- `Entity` defines the common lifecycle and spatial contract for experiment objects.
- `Position`, `BiPosition`, and `TriPosition` provide shared spatial representations.
- `Grid` is an intentionally minimal shared grid contract; concrete grid behavior is implemented inside each experiment module.

