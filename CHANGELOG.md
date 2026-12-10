# Release 3.5

### General

- Fix lag-spike in certain scenarios (fog, underwater, etc)
- Change conditions to show sky underwater and in the end, even while dragon is alive
- Use modern resource loader in 1.21.10+
- Use fabric events instead of custom implementation
- Add setting for preloading textures on pack load
    - They preload regardless of the setting in 26.3+
- New setting for 26.4+ to determine if the sky occluder should render or not (defaults to false)
- Refactor more code