package task12

// A direct subclass of IoError, allowed because it is the same package + module.
class DiskFull(val freeMb: Int) : IoError("Disk full, only $freeMb MB free")
