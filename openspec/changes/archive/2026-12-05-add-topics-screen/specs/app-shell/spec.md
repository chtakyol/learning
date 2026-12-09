# Spec Delta

## MODIFIED Requirements

### Requirement: Navigation shell

The app SHALL present a navigation host as its root content whose start destination is a Topics screen, and every destination SHALL be addressable by a stable route.

#### Scenario: Launch destination

- **WHEN** the app finishes startup
- **THEN** the Topics screen is the visible content

#### Scenario: Route resolution

- **WHEN** navigation is asked to open a declared destination
- **THEN** the matching screen becomes visible and the previous destination remains on the back stack
