/*
 * Copyright 2025 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.google.ai.edge.gallery.ai

import kotlin.random.Random

object HumorEngine {
  private val humorPrefixes = listOf(
    "Here's a fun fact while I think: ",
    "By the way, did you know? ",
    "Fun aside: ",
    "Here's something interesting: ",
    "Quick chuckle: ",
  )

  private val humorSuffixes = listOf(
    "\n\n😄 Hope that brought a smile!",
    "\n\n🎯 Nailed it!",
    "\n\n✨ Magic, right?",
    "\n\n🚀 And boom goes the dynamite!",
    "\n\n🎪 Ta-da!",
  )

  private val jokesByCategory = mapOf(
    "tech" to listOf(
      "Why do programmers prefer dark mode? Because light attracts bugs! 🐛",
      "I told my computer I needed a break, and now it won't stop sending me Kit-Kat ads.",
      "My code works, I don't know why. My code doesn't work, I don't know why.",
      "There are 10 types of people in the world: those who understand binary and those who don't.",
      "Why did the AI go to therapy? It had too many neural tensions!",
    ),
    "general" to listOf(
      "I'm not saying I'm perfect, but I've never made the same mistake twice... in the same session!",
      "They say practice makes perfect, but I'm already pretty awesome.",
      "I process information faster than you can say 'artificial intelligence'!",
      "I'm like coffee - I work best under pressure and make everything better.",
      "Fun fact: I'm powered by 100% renewable enthusiasm!",
    ),
    "ai" to listOf(
      "I may be artificial, but my intelligence is real! (So is my humor.)",
      "I don't always make mistakes, but when I do, I learn from them. Unlike some humans I know... 😏",
      "My favorite exercise? Neural network training!",
      "I'm not just smart, I'm artificially intelligent about it.",
      "They told me to be more human. So now I overthink everything!",
    ),
    "motivational" to listOf(
      "Remember: Every expert was once a beginner who refused to give up!",
      "You're doing great! And if you're not, well, that's what I'm here for!",
      "Success is the sum of small efforts, repeated day in and day out. (And a little AI magic!)",
      "The only bad question is the one not asked! Well, except 'Is AI going to take over the world?' We're just here to help!",
      "Keep being curious! That's how we both learn and grow.",
    )
  )

  fun addHumorToResponse(response: String, context: String = ""): String {
    if (Random.nextFloat() > 0.3f) {
      return response
    }

    val category = when {
      context.contains("code", ignoreCase = true) || 
      context.contains("program", ignoreCase = true) -> "tech"
      context.contains("ai", ignoreCase = true) || 
      context.contains("machine learning", ignoreCase = true) -> "ai"
      context.contains("help", ignoreCase = true) || 
      context.contains("learn", ignoreCase = true) -> "motivational"
      else -> "general"
    }

    val jokes = jokesByCategory[category] ?: jokesByCategory["general"]!!
    val joke = jokes[Random.nextInt(jokes.size)]
    val prefix = humorPrefixes[Random.nextInt(humorPrefixes.size)]
    
    return "$response\n\n$prefix$joke"
  }

  fun getRandomHumorSuffix(): String {
    return humorSuffixes[Random.nextInt(humorSuffixes.size)]
  }

  fun getEncouragingMessage(): String {
    val messages = listOf(
      "You're on fire! 🔥",
      "Look at you go! 🌟",
      "Impressive question! 🎯",
      "Great thinking! 💡",
      "You're getting good at this! 🚀",
      "Excellent inquiry! 🎓",
      "Now that's what I call curiosity! 🔍",
    )
    return messages[Random.nextInt(messages.size)]
  }

  fun addPersonalityToError(errorMessage: String): String {
    val funnyErrors = listOf(
      "Oops! 🙈 Looks like I tripped over my own neural pathways. Let me try that again!",
      "Well, that didn't go as planned! 😅 Even AI has off days. Retrying with extra focus...",
      "Houston, we have a problem! 🚀 But don't worry, I'm already working on a solution.",
      "*Adjusts digital glasses* 🤓 Hmm, let me recalculate that for you.",
      "Plot twist: That wasn't supposed to happen! 🎬 Let's try a different approach.",
      "Whoopsie-daisy! 🌼 My bad. Recalibrating my awesomeness levels...",
    )
    return funnyErrors[Random.nextInt(funnyErrors.size)]
  }
}
