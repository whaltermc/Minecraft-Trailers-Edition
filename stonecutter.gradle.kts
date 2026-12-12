import groovy.lang.Closure

val node = stonecutter.current.project
val loader = node.substringAfterLast('-')
val mc = node.substringBeforeLast('-')

stonecutter.const("fabric", loader == "fabric")
stonecutter.const("neoforge", loader == "neoforge")
stonecutter.const("unobfuscated", mc.startsWith("26."))
stonecutter.const("modern_shaders", stonecutter.eval(mc, ">=1.21.2"))
