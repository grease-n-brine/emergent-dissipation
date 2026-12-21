# Nonequilibrium Cellular Organization v6

> **Project Status: SCAFFOLD.** The 2D grid and starter simulation reuse the Conway Engine; V6-specific rules remain open.

This module provides a starting point for experiments with local rules and organized cell patterns on a finite 2D grid under nonequilibrium conditions. It reuses the Conway Engine's environment, resource field, synchronous updates, and activity and energy displays. The current window runs Conway B3/S23 with the existing M0 resource mode as a reference. The environment accepts the shared `BinaryCellularRule` contract, so future V6 rules can replace Conway without duplicating the grid. The inherited mechanics do not prescribe a specific V6 model.

## Quick Start

Build the module and its dependencies with `mvn -pl v6_nonequilibrium -am package`. Run `greasenbrine.nonequilibrium.Nonequilibrium` from the IDE. Press Space to start the simulation.

## Design Record

The grid and visualization are established. V6-specific state interpretation, local rule sets, and criteria for persistence or organized function remain unspecified. The model is not assigned a particular application domain.
