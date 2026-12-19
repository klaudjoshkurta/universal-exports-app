package com.klaudjoshkurta.qlabs.feature.briefings.missions

import com.klaudjoshkurta.qlabs.feature.briefings.missions.Allegiance.Ally
import com.klaudjoshkurta.qlabs.feature.briefings.missions.Allegiance.Hostile
import com.klaudjoshkurta.qlabs.feature.briefings.missions.Allegiance.Unknown

internal val novelMissions = listOf(
    Mission(
        id = "live-and-let-die-novel",
        title = "Live and Let Die",
        medium = Medium.Novel,
        year = 1954,
        region = "New York / Florida / Jamaica",
        threat = "Funding of Soviet espionage",
        orders = listOf(
            "Seventeenth-century gold coins are turning up in Harlem and Florida. We think they come from a hoard that the pirate Henry Morgan buried in Jamaica.",
            "The man selling them calls himself Mr Big. He is an agent of SMERSH, and the proceeds pay for Soviet operations in America.",
            "Work with the CIA in New York. Find out how the gold gets in, then go to Jamaica and close the source."
        ),
        objectives = listOf(
            "Get a look at Mr Big in Harlem",
            "Find out how the coins enter Florida",
            "Train for the swim with Quarrel",
            "Plant the mine on Mr Big's yacht",
            "Bring Solitaire out alive"
        ),
        people = listOf(
            Person("Mr Big", "SMERSH agent", "Real name Buonaparte Ignace Gallia. Uses voodoo to keep his people afraid.", Hostile),
            Person("The Robber", "Gunman", "Guards the fish warehouse in Florida.", Hostile),
            Person("Solitaire", "Fortune teller", "Mr Big believes she can tell when people lie. She can also lie herself.", Unknown),
            Person("Felix Leiter", "CIA", "Good company. Likes jazz.", Ally),
            Person("Quarrel", "Fisherman", "Knows every reef. Do what he says in the water.", Ally)
        ),
        route = listOf(
            Stop("Harlem, New York", "Visit the nightclubs", 40.8116, -73.9465),
            Stop("St. Petersburg, Florida", "Inspect the fish warehouse", 27.7676, -82.6403),
            Stop("Jamaica", "Train with Quarrel", 18.3686, -76.8897),
            Stop("Mr Big's island", "Cross under water, at night")
        ),
        kit = listOf(
            Kit("Aqualung", "For the crossing. Sharks and barracuda reported."),
            Kit("Limpet mine", "Set the fuse with care. You may be nearby.")
        ),
        signal = Signal(
            "Look under the fish. The coins are at the bottom of the tanks.",
            "QUARREL",
            "He will teach you to dive."
        ),
        debrief = "The coins crossed into Florida beneath tanks of poisonous fish. Leiter lost an arm and a leg to a shark in the same warehouse. Bond swam to the island and fixed the mine, but was caught. Mr Big meant to drag him and Solitaire over the reef behind the yacht. The mine went off seconds before they reached it. Mr Big survived the blast and did not survive the sharks."
    ),
    Mission(
        id = "moonraker-novel",
        title = "Moonraker",
        medium = Medium.Novel,
        year = 1955,
        region = "London / Kent",
        threat = "Nuclear attack on London",
        orders = listOf(
            "This began as a favour. Sir Hugo Drax, national hero, wins too often at bridge in my club. I should like to know why a man so rich would cheat.",
            "Drax is building Moonraker, the rocket meant to defend this country. A security officer at the site has been shot dead. You will take his place.",
            "The whole country will be watching the first launch. Make certain that it is only a test."
        ),
        objectives = listOf(
            "Beat Drax at bridge",
            "Find out why your predecessor died",
            "Earn the trust of Gala Brand",
            "Check the rocket's flight plan",
            "Send Moonraker somewhere harmless"
        ),
        people = listOf(
            Person("Sir Hugo Drax", "Industrialist", "Says he remembers nothing before the war hospital. A cheat.", Unknown),
            Person("Krebs", "Drax's man", "Caught going through your room.", Hostile),
            Person("Gala Brand", "Special Branch", "Undercover as Drax's assistant. Does the sums herself.", Ally),
            Person("M", "Head of the Service", "Will be at the card table with you.", Ally)
        ),
        route = listOf(
            Stop("Blades, London", "M's club. Bridge, for high stakes"),
            Stop("Rocket site, between Dover and Deal", "Report as security officer", 51.1870, 1.4040),
            Stop("Central London", "Follow Drax's car")
        ),
        kit = listOf(
            Kit("A stacked pack of cards", "He cheats, so you may. Once."),
            Kit("Your Bentley", "Fast enough, if the road stays clear.")
        ),
        signal = Signal(
            "Compare the figures. This rocket is not aimed at the sea.",
            "BLADES",
            "The club where it started."
        ),
        debrief = "Drax was Graf Hugo von der Drache, a German commando who had been hurt by his own bomb in Allied uniform and kept the British identity he was given. The warhead was real, supplied by the Soviets and meant for London, and he had bet against the pound as well. Brand worked out a new course and Bond reset the gyros. Moonraker came down in the sea on the submarine carrying Drax away. Brand is engaged to another officer."
    ),
    Mission(
        id = "diamonds-are-forever-novel",
        title = "Diamonds Are Forever",
        medium = Medium.Novel,
        year = 1956,
        region = "Sierra Leone / New York / Las Vegas",
        threat = "Diamond smuggling",
        orders = listOf(
            "Diamonds are leaking out of the mines in Sierra Leone and reaching the United States through London. We know of one courier, a burglar called Peter Franks.",
            "You'll take his place and follow the pipeline to the other end. The first contact is a Miss Case.",
            "The buyers are an American gang, the Spangled Mob, run by two brothers. I want both."
        ),
        objectives = listOf(
            "Take the place of Peter Franks",
            "Carry the stones to New York",
            "Collect your fee in Las Vegas",
            "Escape from Spectreville",
            "Close the pipeline in Africa"
        ),
        people = listOf(
            Person("Seraffimo Spang", "Gang leader", "Owns the Tiara Hotel and a private Wild West town.", Hostile),
            Person("Jack Spang", "The other brother", "Nobody we've asked has met him lately.", Hostile),
            Person("Wint and Kidd", "Killers", "They travel as a pair.", Hostile),
            Person("Tiffany Case", "Smuggler", "Tough and guarded. May be tired of the people she works for.", Unknown),
            Person("Felix Leiter", "Pinkertons", "Left the CIA. Now investigates crooked racing.", Ally)
        ),
        route = listOf(
            Stop("London, England", "Meet Tiffany Case", 51.5074, -0.1278),
            Stop("Saratoga Springs, New York", "Place a bet on a fixed race", 43.0831, -73.7846),
            Stop("Las Vegas, Nevada", "The Tiara Hotel", 36.1716, -115.1391),
            Stop("Spectreville", "Spang's restored ghost town"),
            Stop("Freetown, Sierra Leone", "On to where the stones begin", 8.4657, -13.2317)
        ),
        kit = listOf(
            Kit("Papers for Peter Franks", "Burglar turned courier. Learn his habits."),
            Kit("Golf balls", "The diamonds are inside. Don't play with them.")
        ),
        signal = Signal(
            "The voice on the telephone, the one called ABC, is the missing brother.",
            "TIFFANY",
            "Your first contact."
        ),
        debrief = "Bond sent Seraffimo Spang's private train down a dead-end track and shot him before it crashed. Wint and Kidd followed Bond and Tiffany Case aboard the Queen Elizabeth and did not live to leave it. Jack Spang, known on the telephone as ABC, began killing everyone in the pipeline to close it. Bond was waiting at the last rendezvous in Africa and shot down his helicopter."
    ),
    Mission(
        id = "from-russia-with-love-novel",
        title = "From Russia, with Love",
        medium = Medium.Novel,
        year = 1957,
        region = "Istanbul / Orient Express",
        threat = "Possible entrapment",
        orders = listOf(
            "A Soviet cipher clerk in Istanbul wants to come over. She says she has fallen in love with your photograph. I know how it sounds.",
            "She is offering a Spektor, their decoding machine. We want one badly enough to take the risk, and they may be counting on that.",
            "She'll come only if you collect her yourself. Go to Istanbul, work with Kerim and bring both of them home."
        ),
        objectives = listOf(
            "Meet Darko Kerim in Istanbul",
            "Judge whether Romanova is genuine",
            "Leave Turkey with the Spektor",
            "Survive the Orient Express",
            "Find Rosa Klebb in Paris"
        ),
        people = listOf(
            Person("Rosa Klebb", "SMERSH", "Head of Operations and Executions. Mind her shoes.", Hostile),
            Person("Kronsteen", "SMERSH planner", "Chess player. Thinks many moves ahead.", Hostile),
            Person("Tatiana Romanova", "Cipher clerk", "Has not been told everything. Nor have you.", Unknown),
            Person("Darko Kerim", "Our head of station in Turkey", "Excellent man. Trust him.", Ally),
            Person("Captain Nash", "Says he is one of ours", "Joins the train at Trieste.", Unknown)
        ),
        route = listOf(
            Stop("Istanbul, Turkey", "Meet Kerim, then Romanova", 41.0082, 28.9784),
            Stop("The Orient Express", "West, with three Soviet agents aboard"),
            Stop("Trieste", "Nash boards here", 45.6495, 13.7768),
            Stop("Paris, France", "Deliver the Spektor", 48.8566, 2.3522)
        ),
        kit = listOf(
            Kit("Q Branch attaché case", "Hidden throwing knives and fifty gold sovereigns."),
            Kit("Cigarette case", "Metal. Keep it close."),
            Kit("A book", "For the journey.")
        ),
        signal = Signal(
            "London sent nobody to Trieste. Do not sleep.",
            "SPEKTOR",
            "The machine she is offering."
        ),
        debrief = "It was a trap from the start. SMERSH wanted Bond dead and the Service disgraced, and the Spektor was rigged to explode. Kerim was killed on the train. Nash was their executioner, Red Grant, who explained the plan and then fired at Bond's heart. The cigarette case stopped the bullet. In Paris, Klebb was caught, but kicked Bond with a poisoned blade in her shoe. He was last seen falling to the floor."
    ),
    Mission(
        id = "dr-no-novel",
        title = "Dr. No",
        medium = Medium.Novel,
        year = 1958,
        region = "Jamaica",
        threat = "Sabotage of missile tests",
        orders = listOf(
            "You've been ill, so this is something gentle. Commander Strangways, our man in Kingston, has disappeared together with his secretary.",
            "He had been looking into Crab Key, a private island that produces guano. Two people from the Audubon Society died there. The owner is a Dr Julius No.",
            "It's probably nothing. Find out where Strangways went, and get some sun."
        ),
        objectives = listOf(
            "Find out what Strangways was working on",
            "Cross to Crab Key unseen",
            "Identify the dragon",
            "Survive Dr No's obstacle course",
            "End the sabotage of American missiles"
        ),
        people = listOf(
            Person("Dr Julius No", "Owner of Crab Key", "Lost both hands years ago. Studies how much pain a body can stand.", Hostile),
            Person("Honeychile Rider", "Shell collector", "Comes to the island for rare shells. Resourceful.", Ally),
            Person("Quarrel", "Boatman", "Has worked with you before. Uneasy about the dragon.", Ally)
        ),
        route = listOf(
            Stop("Kingston, Jamaica", "Strangways's station", 17.9712, -76.7936),
            Stop("Crab Key", "Dr No's island. Do not land by day")
        ),
        kit = listOf(
            Kit("Walther PPK", "Replaces your Beretta. Not open to discussion."),
            Kit("Smith & Wesson revolver", "For longer range."),
            Kit("A canoe", "No engine, no noise.")
        ),
        signal = Signal(
            "The dragon is a machine. Look for its tracks.",
            "STRANGWAYS",
            "The man you were sent to find."
        ),
        debrief = "The dragon was an armoured swamp buggy with a flamethrower. It killed Quarrel. Beneath the island, Dr No was working with the Russians to sabotage American test missiles. He put Bond through a tunnel of shocks, burns and spiders that ended with a giant squid. Bond reached the dock, took over the loading machine and buried Dr No under his own guano."
    ),
    Mission(
        id = "you-only-live-twice-novel",
        title = "You Only Live Twice",
        medium = Medium.Novel,
        year = 1964,
        region = "Japan",
        threat = "The Garden of Death",
        orders = listOf(
            "You have not been yourself since Tracy died, and I had planned to let you go. I'm giving you one impossible job instead. Your number for this is 7777.",
            "The Japanese are reading Soviet signals under the name Magic 44. Persuade Tiger Tanaka, who runs their service, to share them with us.",
            "It's a matter for diplomacy. If Tanaka asks for something in return, use your judgement."
        ),
        objectives = listOf(
            "Win Tiger Tanaka's trust",
            "Learn his price for Magic 44",
            "Identify Dr Shatterhand",
            "Enter the castle on Kyushu",
            "Settle the account"
        ),
        people = listOf(
            Person("Dr Guntram Shatterhand", "Castle owner", "Fills his grounds with poisonous plants. People go there to die.", Hostile),
            Person("Tiger Tanaka", "Head of Japanese intelligence", "A friend, if you earn it.", Ally),
            Person("Dikko Henderson", "Australian intelligence", "Your introduction to Japan. Pace yourself.", Ally),
            Person("Kissy Suzuki", "Former film star", "Will shelter you near the castle.", Ally)
        ),
        route = listOf(
            Stop("Tokyo, Japan", "Meet Henderson and Tanaka", 35.6762, 139.6503),
            Stop("Kyushu, Japan", "Prepare for the castle", 33.5902, 130.4017),
            Stop("Shatterhand's castle", "Enter alone")
        ),
        kit = listOf(
            Kit("Papers for Taro Todoroki", "A coal miner who cannot speak. Say nothing."),
            Kit("Dark clothing", "For climbing and swimming at night."),
            Kit("Wooden staff", "The only weapon you'll have.")
        ),
        signal = Signal(
            "Look again at the photograph. You know him, and you know her.",
            "SHATTERHAND",
            "The name on the castle."
        ),
        debrief = "Shatterhand was Blofeld, and the woman beside him was Irma Bunt. Bond kept that to himself and went in alone. He fought Blofeld, staff against sword, and strangled him, then used the castle's own geyser to destroy it. Bond was hurt escaping and lost his memory. The newspapers printed his obituary. He was alive, fishing with Kissy Suzuki, until a scrap of newspaper mentioned Vladivostok."
    ),
    Mission(
        id = "golden-gun-novel",
        title = "The Man with the Golden Gun",
        medium = Medium.Novel,
        year = 1965,
        region = "Jamaica",
        threat = "Professional assassin",
        orders = listOf(
            "You came back from Russia and tried to kill me in my own office. The doctors tell me that was not your doing, and that you are well again.",
            "Francisco Scaramanga is a Cuban assassin. We believe he has killed several of our people. He carries a gold-plated Colt .45.",
            "Find him and kill him. Others have thought it impossible. If you succeed, we'll consider the other matter closed."
        ),
        objectives = listOf(
            "Pick up Scaramanga's trail in Jamaica",
            "Take the job he offers you",
            "Listen in on the investors' meeting",
            "Leave the train alive",
            "Finish it in the swamp"
        ),
        people = listOf(
            Person("Francisco Scaramanga", "Assassin", "Known for his golden gun, and proud of it.", Hostile),
            Person("The investors", "Gangsters and a KGB man", "Interests in hotels, sugar and drugs.", Hostile),
            Person("Felix Leiter", "CIA", "Recalled to duty. Posing as an engineer.", Ally),
            Person("Mary Goodnight", "Secret Service, Jamaica", "Loyal and resourceful.", Ally)
        ),
        route = listOf(
            Stop("Kingston, Jamaica", "Make contact with the station", 17.9712, -76.7936),
            Stop("Savanna-la-Mar, Jamaica", "Scaramanga has been seen here", 18.2190, -78.1332),
            Stop("Scaramanga's hotel", "Half built. The meeting is here")
        ),
        kit = listOf(
            Kit("Papers for Mark Hazard", "Your cover. Looking for work."),
            Kit("Walther PPK", "Keep it out of sight."),
            Kit("Listening devices", "Leiter is fitting these in the meeting room.")
        ),
        signal = Signal(
            "When he is beaten, watch his hands. There is a second gun.",
            "HAZARD",
            "The surname on your papers."
        ),
        debrief = "Scaramanga hired Mark Hazard as an assistant, then learned who he was from the KGB's man. He planned to entertain his guests by shooting Bond on a sightseeing train. Bond and Leiter turned it around and killed most of the investors. Wounded in the swamp, Scaramanga lulled Bond off guard and fired a hidden golden derringer. Bond was hit, and shot him dead."
    )
)
