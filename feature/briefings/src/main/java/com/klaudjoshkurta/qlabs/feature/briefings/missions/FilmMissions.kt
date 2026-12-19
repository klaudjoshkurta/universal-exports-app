package com.klaudjoshkurta.qlabs.feature.briefings.missions

import com.klaudjoshkurta.qlabs.feature.briefings.missions.Allegiance.Ally
import com.klaudjoshkurta.qlabs.feature.briefings.missions.Allegiance.Hostile
import com.klaudjoshkurta.qlabs.feature.briefings.missions.Allegiance.Unknown

internal val filmMissions = listOf(
    Mission(
        id = "goldfinger-film",
        title = "Goldfinger",
        medium = Medium.Film,
        year = 1964,
        region = "Miami / Switzerland / Kentucky",
        threat = "Economic sabotage",
        orders = listOf(
            "Auric Goldfinger deals in bullion, legally as far as anyone can prove. The Bank of England believes he is moving gold out of the country, and cannot see how.",
            "Get close to him. He likes to win and he cheats to do it, so give him a game. You'll have a bar of recovered Nazi gold to hold his attention.",
            "Find the smuggling route first. Then find out what he wants with that much gold."
        ),
        objectives = listOf(
            "Catch Goldfinger cheating at cards in Miami",
            "Beat him at golf and plant a tracker on his car",
            "Discover how the gold leaves England",
            "Learn what Operation Grand Slam is",
            "Stop the device inside Fort Knox"
        ),
        people = listOf(
            Person("Auric Goldfinger", "Bullion dealer", "Obsessed with gold. A bad loser.", Hostile),
            Person("Oddjob", "Manservant", "Immensely strong. Watch the steel-brimmed hat.", Hostile),
            Person("Pussy Galore", "Pilot", "Flies for Goldfinger and leads his squad of pilots. May be persuadable.", Unknown),
            Person("Felix Leiter", "CIA", "Your contact in Miami and Kentucky.", Ally)
        ),
        route = listOf(
            Stop("Miami Beach, Florida", "Observe the card game", 25.8180, -80.1220),
            Stop("Kent, England", "Golf at Goldfinger's club"),
            Stop("Furka Pass, Switzerland", "Follow the Rolls-Royce", 46.5726, 8.4149),
            Stop("Fort Knox, Kentucky", "Protect the bullion depository", 37.8831, -85.9652)
        ),
        kit = listOf(
            Kit("Aston Martin DB5", "Modified by Q Branch. Ask before pressing anything."),
            Kit("Two tracking devices", "One for his car, one to carry."),
            Kit("Gold bar", "Recovered Nazi bullion, to be used as bait. Sign for it.")
        ),
        signal = Signal(
            "The car is the cargo. Look at the bodywork of the Rolls.",
            "ODDJOB",
            "The man in the steel-brimmed hat."
        ),
        debrief = "Goldfinger's Rolls-Royce was itself the smuggled gold, built into the bodywork. Grand Slam was never a robbery: a Chinese bomb would have made the Fort Knox reserve radioactive and sent the value of his own stock soaring. Galore swapped the nerve gas for something harmless and alerted the authorities. A specialist shut off the bomb with seven seconds left. Goldfinger died later, sucked through the window of a pressurised jet."
    ),
    Mission(
        id = "thunderball-film",
        title = "Thunderball",
        medium = Medium.Film,
        year = 1965,
        region = "Bahamas",
        threat = "Nuclear blackmail",
        orders = listOf(
            "A Vulcan bomber has vanished on a training flight with two atomic bombs aboard. SPECTRE has them.",
            "They want £100 million within seven days. If it isn't paid, a major city in Britain or the United States will be destroyed. Every Double-O is on alert.",
            "You recognised the dead man at Shrublands as François Derval, who was meant to be on that aircraft. His sister is in Nassau. Start with her."
        ),
        objectives = listOf(
            "Make contact with Domino in Nassau",
            "Inspect the hull of the Disco Volante",
            "Find the missing Vulcan",
            "Learn where the bombs are being moved",
            "Stop Largo leaving with the second bomb"
        ),
        people = listOf(
            Person("Emilio Largo", "Yacht owner", "Number Two in SPECTRE. Keeps sharks.", Hostile),
            Person("Fiona Volpe", "SPECTRE agent", "Charming, armed and very good at her work.", Hostile),
            Person("Domino Derval", "Largo's companion", "Doesn't know her brother is dead.", Unknown),
            Person("Felix Leiter", "CIA", "Will help you search from the air.", Ally)
        ),
        route = listOf(
            Stop("Shrublands, England", "Where the trail began"),
            Stop("Nassau, Bahamas", "Find Domino and Largo", 25.0480, -77.3554),
            Stop("Off Nassau", "Search the shallows for the aircraft")
        ),
        kit = listOf(
            Kit("Underwater infrared camera", "For photographing a hull at night."),
            Kit("Miniature breather", "A few minutes of air, no tank."),
            Kit("Geiger counter", "Hidden in an ordinary camera.")
        ),
        signal = Signal(
            "There is a hatch below the waterline. Search under the yacht.",
            "DOMINO",
            "Derval's sister."
        ),
        debrief = "SPECTRE had replaced Derval with a surgically altered double, who landed the Vulcan in shallow water and was killed for his trouble. One bomb was recovered after an underwater battle with Largo's divers. Largo ran with the second aboard the Disco Volante. Domino killed him with a speargun, and everyone left aboard jumped seconds before the yacht hit the rocks and exploded."
    ),
    Mission(
        id = "ohmss-film",
        title = "On Her Majesty's Secret Service",
        medium = Medium.Film,
        year = 1969,
        region = "Portugal / Switzerland",
        threat = "Biological warfare",
        orders = listOf(
            "Ernst Stavro Blofeld wants to be a count. He has asked the College of Arms in London to confirm his claim to the title of de Bleuchamp.",
            "That gives you a way in. Go as Sir Hilary Bray, the genealogist handling his case. Leave the gun behind.",
            "Blofeld runs an allergy clinic on a Swiss mountain called Piz Gloria. Find out what he is really doing there. We can't arrest him on Swiss soil, so lure him over the border if you can."
        ),
        objectives = listOf(
            "Trace Blofeld through his lawyer in Bern",
            "Enter Piz Gloria as Sir Hilary Bray",
            "Find out what the patients are being trained to do",
            "Get off the mountain alive",
            "Destroy the institute"
        ),
        people = listOf(
            Person("Ernst Stavro Blofeld", "Head of SPECTRE", "Vain about his ancestry. Use it.", Hostile),
            Person("Irma Bunt", "Blofeld's deputy", "Enforces the rules at Piz Gloria. Misses nothing.", Hostile),
            Person("Marc-Ange Draco", "Head of the Unione Corse", "A criminal, but a useful one. Has men and helicopters.", Ally),
            Person("Tracy di Vicenzo", "Draco's daughter", "Fearless behind the wheel.", Ally)
        ),
        route = listOf(
            Stop("Portugal", "Meet Draco"),
            Stop("Bern, Switzerland", "Search the office of Gebrüder Gumbold", 46.9480, 7.4474),
            Stop("Piz Gloria, Schilthorn", "Enter the clinic", 46.5573, 7.8353),
            Stop("Lauterbrunnen", "The way out, on skis", 46.5935, 7.9091)
        ),
        kit = listOf(
            Kit("Safe cracker and copier", "Slow and heavy. Arrange delivery."),
            Kit("Sir Hilary's credentials", "Learn the heraldry before you arrive."),
            Kit("Aston Martin DBS", "For the drive to Portugal.")
        ),
        signal = Signal(
            "The patients are the weapon. They carry it home and wait for orders.",
            "BLEUCHAMP",
            "The title he wants to prove is his."
        ),
        debrief = "Twelve patients had been hypnotised to spread germs that would ruin the world's agriculture. Blofeld's price was an amnesty and his title. M was told to pay, so Bond went in with Draco's men instead and Piz Gloria was destroyed. Bond and Tracy married in Portugal. When they stopped on the drive away, Blofeld and Bunt passed and opened fire. Tracy was killed."
    ),
    Mission(
        id = "spy-who-loved-me-film",
        title = "The Spy Who Loved Me",
        medium = Medium.Film,
        year = 1977,
        region = "Egypt / Sardinia",
        threat = "Nuclear war",
        orders = listOf(
            "We've lost a ballistic missile submarine. So have the Russians, which is the only reassuring part.",
            "Somebody can track submarines under water. Plans for a system that does it are being offered for sale in Egypt. Get the microfilm before anyone else does.",
            "The KGB has sent its own agent, Major Amasova. If London and Moscow agree a truce, you'll be working together. Try to be civil."
        ),
        objectives = listOf(
            "Recover the microfilm in Egypt",
            "Agree terms with Major Amasova",
            "Visit Stromberg's base off Sardinia",
            "Find out where the tanker Liparus goes",
            "Stop both missile launches"
        ),
        people = listOf(
            Person("Karl Stromberg", "Shipping tycoon", "Prefers the sea to people, and means it.", Hostile),
            Person("Jaws", "Assassin", "Very tall. Steel teeth. Hard to kill.", Hostile),
            Person("Anya Amasova", "KGB, code name Triple X", "Every bit your equal. Recently lost someone.", Unknown),
            Person("Q", "Quartermaster", "Will hand over the car in person, with instructions.", Ally)
        ),
        route = listOf(
            Stop("Cairo, Egypt", "Find the seller", 30.0444, 31.2357),
            Stop("Sardinia, Italy", "Pose as a marine biologist", 41.1000, 9.5300),
            Stop("Atlantis", "Stromberg's underwater base"),
            Stop("The Liparus", "Supertanker, whereabouts unknown")
        ),
        kit = listOf(
            Kit("Lotus Esprit", "Also a submarine. Close the windows first."),
            Kit("Ski pole gun", "Looks like a ski pole until it doesn't."),
            Kit("Message watch", "Prints orders from London on tape.")
        ),
        signal = Signal(
            "The tanker has never entered a port. Ask what it is carrying.",
            "ATLANTIS",
            "Stromberg's home beneath the sea."
        ),
        debrief = "The Liparus was a floating dock with both missing submarines inside. Stromberg meant to fire on Moscow and New York, let the world destroy itself and start again under water. Bond freed the captured crews and tricked the two submarines into firing on each other. Stromberg was killed and Atlantis sunk. Amasova had sworn to kill Bond over the death of her lover. She changed her mind."
    ),
    Mission(
        id = "for-your-eyes-only-film",
        title = "For Your Eyes Only",
        medium = Medium.Film,
        year = 1981,
        region = "Spain / Italy / Greece",
        threat = "Loss of a submarine command system",
        orders = listOf(
            "The surveillance ship St Georges has gone down in the Ionian Sea. She was carrying ATAC, the transmitter that can give orders to our Polaris submarines.",
            "Sir Timothy Havelock was looking for the wreck on our behalf. He and his wife have been murdered by a Cuban named Gonzales. Find out who paid him.",
            "The KGB knows what we've lost and has a contact in Greece working on it. Get to ATAC first."
        ),
        objectives = listOf(
            "Find out who hired Gonzales",
            "Identify Locque and follow him to Cortina",
            "Work out which Greek is lying",
            "Reach the wreck of the St Georges",
            "Keep ATAC out of Soviet hands"
        ),
        people = listOf(
            Person("Aris Kristatos", "Businessman and informant", "Very well connected. Offers help freely.", Unknown),
            Person("Milos Columbo", "Smuggler, known as the Dove", "Kristatos says he's your man. Hear both sides.", Unknown),
            Person("Emile Locque", "Enforcer", "Seen paying Gonzales. Says very little.", Hostile),
            Person("Melina Havelock", "Daughter of Sir Timothy", "Skilled diver, good with a crossbow. Wants revenge.", Ally)
        ),
        route = listOf(
            Stop("Spain", "Gonzales's villa"),
            Stop("Cortina d'Ampezzo, Italy", "Meet Ferrara, your contact", 46.5405, 12.1357),
            Stop("Corfu, Greece", "Approach Columbo at the casino", 39.6243, 19.9217),
            Stop("St Cyril's", "Abandoned mountaintop monastery")
        ),
        kit = listOf(
            Kit("Identigraph", "Describe a face to Q's computer and it finds the name."),
            Kit("The Havelocks' submarine", "Seats two. Melina knows how to drive it."),
            Kit("Climbing gear", "For the last part.")
        ),
        signal = Signal(
            "The man who warned you about the Dove is the one working for Moscow.",
            "COLUMBO",
            "The smuggler's surname."
        ),
        debrief = "Kristatos was the KGB's man, and had pointed Bond at his old rival Columbo. Melina and Bond raised ATAC from the wreck only for Kristatos to take it. Columbo and his men helped them break into St Cyril's, where Columbo killed Kristatos with a thrown knife. When General Gogol landed to collect, Bond threw ATAC off the cliff. Neither side has it, and Gogol left without an argument."
    ),
    Mission(
        id = "living-daylights-film",
        title = "The Living Daylights",
        medium = Medium.Film,
        year = 1987,
        region = "Bratislava / Tangier / Afghanistan",
        threat = "Arms and opium trafficking",
        orders = listOf(
            "General Georgi Koskov of the KGB wishes to defect. He'll slip out of a concert hall in Bratislava. You will cover him against snipers.",
            "Koskov says General Pushkin, the new head of the KGB, has revived an old policy: death to spies. One of our agents was killed in Gibraltar, with a note saying as much.",
            "If that's true, Pushkin has to be stopped. Trust what you see over what you're told."
        ),
        objectives = listOf(
            "Get Koskov out of Bratislava",
            "Find the cellist who held the rifle",
            "Question Pushkin in Tangier",
            "Discover what Koskov is buying in Afghanistan",
            "Destroy the shipment"
        ),
        people = listOf(
            Person("Georgi Koskov", "KGB general", "Warm and persuasive. Our defector.", Unknown),
            Person("Leonid Pushkin", "Head of the KGB", "Accused by Koskov. No other evidence so far.", Unknown),
            Person("Brad Whitaker", "Arms dealer", "Plays at soldiers.", Hostile),
            Person("Kara Milovy", "Cellist", "Did not hold that rifle like a professional.", Unknown),
            Person("Kamran Shah", "Mujahideen leader", "You may meet him in a cell.", Ally)
        ),
        route = listOf(
            Stop("Bratislava, Czechoslovakia", "Cover the defection", 48.1486, 17.1077),
            Stop("The Prater, Vienna", "Meet Saunders", 48.2166, 16.3959),
            Stop("Tangier, Morocco", "Find Pushkin and Whitaker", 35.7595, -5.8340),
            Stop("Soviet air base, Afghanistan", "Follow the diamonds")
        ),
        kit = listOf(
            Kit("Key ring finder", "Whistle to release stun gas. A different whistle sets off the charge."),
            Kit("Aston Martin V8", "Fitted out for winter."),
            Kit("Sniper rifle", "For Bratislava only.")
        ),
        signal = Signal(
            "The defection was theatre. Koskov and the arms dealer are partners.",
            "WHITAKER",
            "He plays at soldiers."
        ),
        debrief = "Koskov had faked his defection so that the British would kill Pushkin, who was after him for embezzlement. The cellist was his girlfriend and knew little. Bond and Pushkin staged an assassination to draw Koskov out. He was spending Soviet diamonds on opium, to resell at a profit and buy arms from Whitaker. The opium was lost when the plane crashed. Whitaker is dead and Koskov is on his way back to Moscow."
    ),
    Mission(
        id = "goldeneye-film",
        title = "GoldenEye",
        medium = Medium.Film,
        year = 1995,
        region = "Monte Carlo / Russia / Cuba",
        threat = "Orbital pulse weapon",
        orders = listOf(
            "A Tiger helicopter was stolen in Monte Carlo while you watched. It has turned up at Severnaya in Siberia, beside a radar site that no longer exists.",
            "The site was destroyed by an electromagnetic pulse from orbit. The weapon is Soviet, it's called GoldenEye, and somebody has the controls.",
            "The Janus syndicate is the obvious suspect. Go to St Petersburg and find the man who runs it. Don't make this personal."
        ),
        objectives = listOf(
            "Get a meeting with Janus",
            "Find the survivor from Severnaya",
            "Deal with General Ourumov",
            "Locate the control dish in Cuba",
            "Disable the second satellite"
        ),
        people = listOf(
            Person("Janus", "Head of the syndicate", "Nobody can describe him. Descended from Lienz Cossacks.", Hostile),
            Person("Xenia Onatopp", "Janus pilot", "Enjoys her work. Do not let her get close.", Hostile),
            Person("General Ourumov", "Russian general", "Senior enough to use the weapon. You met him at Arkhangelsk.", Hostile),
            Person("Natalya Simonova", "Programmer", "Survived Severnaya. Knows the system.", Ally),
            Person("Valentin Zukovsky", "Former KGB, now a gangster", "Can arrange the meeting. Has no reason to like you.", Unknown)
        ),
        route = listOf(
            Stop("Monte Carlo, Monaco", "Where the Tiger was taken", 43.7384, 7.4246),
            Stop("Severnaya, Siberia", "Destroyed radar site"),
            Stop("St Petersburg, Russia", "Find Janus", 59.9343, 30.3351),
            Stop("Cuba", "Search for a very large dish")
        ),
        kit = listOf(
            Kit("Pen grenade", "Three clicks arms it, three more disarms it. Don't fidget."),
            Kit("Laser watch", "Cuts through steel."),
            Kit("Rappelling belt", "Fires a line that holds one person.")
        ),
        signal = Signal(
            "Janus knew you at Arkhangelsk. He was on your side then.",
            "SEVERNAYA",
            "The radar site that no longer exists."
        ),
        debrief = "Janus was Alec Trevelyan, an MI6 agent whose death at Arkhangelsk had been staged. He planned to rob the Bank of England electronically and then use GoldenEye to wipe every record of it. Simonova sent the satellite to burn up. Her former colleague Boris clicked the pen grenade once too often. Trevelyan fell from the antenna, and then the antenna fell on Trevelyan."
    ),
    Mission(
        id = "casino-royale-film",
        title = "Casino Royale",
        medium = Medium.Film,
        year = 2006,
        region = "Bahamas / Montenegro / Venice",
        threat = "Terrorist finance",
        orders = listOf(
            "Le Chiffre is a private banker to terrorists. We believe someone has been hired to attack an airliner, and that he stands to profit. Start with the bomb maker in Madagascar.",
            "If the attack fails, he'll owe his clients a fortune and will have to win it back. He plays poker, and there is a game in Montenegro.",
            "You are the best player we have. The Treasury will put up $10 million and send someone to watch it. Beat him and he'll have nowhere to go but us."
        ),
        objectives = listOf(
            "Trace the bomb maker's employer to the Bahamas",
            "Stop the attack at Miami airport",
            "Take a seat at Casino Royale",
            "Clean out Le Chiffre",
            "Find out where the winnings went"
        ),
        people = listOf(
            Person("Le Chiffre", "Banker", "Reads people for a living.", Hostile),
            Person("Vesper Lynd", "HM Treasury", "Holds the money and the right to say no.", Ally),
            Person("René Mathis", "French secret service", "Your local contact.", Ally),
            Person("Felix Leiter", "CIA", "At the same table, playing the same man.", Ally),
            Person("Mr White", "Unknown", "Introduces people to each other. Nothing else on file.", Unknown)
        ),
        route = listOf(
            Stop("Madagascar", "Pursue the bomb maker"),
            Stop("Nassau, Bahamas", "Find Dimitrios", 25.0480, -77.3554),
            Stop("Miami, Florida", "Protect the airliner", 25.7617, -80.1918),
            Stop("Casino Royale, Montenegro", "Play"),
            Stop("Venice, Italy", "Follow the money", 45.4408, 12.3155)
        ),
        kit = listOf(
            Kit("Aston Martin DBS", "Check the glove compartment."),
            Kit("Medical kit with defibrillator", "Linked to London. Hope not to need it."),
            Kit("Tracking implant", "Lets M know where you are. Not optional.")
        ),
        signal = Signal(
            "The tell is false. He wants you to see it.",
            "VESPER",
            "She holds the money."
        ),
        debrief = "Bond lost the first stake to a faked tell, was backed by Leiter, survived being poisoned and won. Le Chiffre tortured him for the password and was shot by Mr White before he got it. Bond resigned to be with Vesper Lynd. In Venice he learned she had been handing over the winnings, because the organisation behind Le Chiffre had threatened to kill the man she loved. She drowned. White left with the money, and Bond found him at Lake Como."
    ),
    Mission(
        id = "skyfall-film",
        title = "Skyfall",
        medium = Medium.Film,
        year = 2012,
        region = "Shanghai / Macau / Scotland",
        threat = "Exposure of undercover agents",
        orders = listOf(
            "A hard drive was stolen in Istanbul. It holds details of NATO agents working undercover. The man who took it is a mercenary named Patrice.",
            "Since then our servers have been hacked and our own building blown up. Whoever did it made sure I was watching.",
            "Find out who Patrice works for, recover the drive and finish Patrice. I've seen your test results, and I'm sending you anyway."
        ),
        objectives = listOf(
            "Follow Patrice to Shanghai",
            "Trace the casino token to Macau",
            "Find the man who hired him",
            "Protect M at the inquiry",
            "Defend Skyfall"
        ),
        people = listOf(
            Person("Raoul Silva", "Cyberterrorist", "Used to be one of us. Holds a grudge.", Hostile),
            Person("Patrice", "Mercenary", "Professional. Leaves nothing behind but a casino token.", Hostile),
            Person("Sévérine", "Silva's associate", "Frightened of her employer. May help.", Unknown),
            Person("Eve Moneypenny", "Field agent", "Has already shot you once. An accident.", Ally),
            Person("Kincade", "Gamekeeper at Skyfall", "Knows the house, including the way out.", Ally)
        ),
        route = listOf(
            Stop("Istanbul, Turkey", "Where the drive was lost", 41.0082, 28.9784),
            Stop("Shanghai, China", "Follow Patrice", 31.2304, 121.4737),
            Stop("Macau", "Cash in the token", 22.1987, 113.5439),
            Stop("Skyfall, Scottish Highlands", "Your childhood home")
        ),
        kit = listOf(
            Kit("Walther PPK", "Coded to your palm. Nobody else can fire it."),
            Kit("Radio beacon", "Sends your position. That's all it does."),
            Kit("Aston Martin DB5", "Out of storage. Still has its extras.")
        ),
        signal = Signal(
            "He wanted to be caught. The laptop is the way in.",
            "KINCADE",
            "The gamekeeper."
        ),
        debrief = "Silva was a former agent whom M had given up to the Chinese around the Hong Kong handover. Being captured was part of his plan to reach her. Bond drew him to Skyfall, where the house was destroyed along with most of Silva's men. Bond killed Silva in the chapel nearby. M had been wounded in the siege and died there. Gareth Mallory has taken over as M."
    )
)
