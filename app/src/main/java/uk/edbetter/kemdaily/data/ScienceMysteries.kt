package uk.edbetter.kemdaily.data

import java.time.LocalDate
import java.time.ZoneOffset
import uk.edbetter.kemdaily.core.game.DailyPlans

enum class MysteryCategory(val label: String, val prompt: String) {
    SCIENTIST("Scientist", "Who am I?"),
    ELEMENT("Element", "What am I?"),
    PLACE("Scientific place", "Where am I?"),
    DISCOVERY("Discovery", "What was discovered?"),
    INSTRUMENT("Instrument", "What is this?"),
    PROCESS("Process", "What process is this?"),
    PHENOMENON("Phenomenon", "What explains this?"),
}

/**
 * From the launch date, each of the day's three mysteries has a role: an easy warm-up, an
 * investigation of what happened, and a final one that asks the player to think deeper.
 */
enum class MysterySlot(val categories: List<MysteryCategory>) {
    WARM_UP(listOf(MysteryCategory.ELEMENT, MysteryCategory.INSTRUMENT, MysteryCategory.PLACE)),
    INVESTIGATION(listOf(MysteryCategory.PROCESS, MysteryCategory.DISCOVERY)),
    THINK_DEEPER(listOf(MysteryCategory.PHENOMENON, MysteryCategory.SCIENTIST)),
}

data class ScienceMystery(
    val id: String,
    val category: MysteryCategory,
    val answer: String,
    val clues: List<String>,
    val story: String,
) {
    val normalizedAnswer: String get() = answer.uppercase().filter(Char::isLetter)
    val wordCount: Int get() = answer.trim().split(Regex("\\s+")).size
}

object ScienceMysteries {
    /** Categories are interleaved so consecutive days feel different. */
    val all = listOf(
        ScienceMystery(
            "marie_curie", MysteryCategory.SCIENTIST, "Marie Curie",
            listOf(
                "I was born in Warsaw in 1867.",
                "I studied invisible rays released by uranium compounds.",
                "I named one element after my homeland, Poland.",
                "My work led to the discovery of polonium and radium.",
                "I was the first person to receive Nobel Prizes in two different sciences.",
            ),
            "Marie Curie helped establish the science of radioactivity and shared the 1903 Physics Nobel Prize before receiving the 1911 Chemistry prize. Her painstaking work with radioactive ores changed physics, chemistry and medicine.",
        ),
        ScienceMystery(
            "gallium", MysteryCategory.ELEMENT, "Gallium",
            listOf(
                "I am a metal that can melt in a warm hand.",
                "My atomic number is 31.",
                "Mendeleev predicted me before I was discovered.",
                "I am used in semiconductors such as gallium arsenide.",
                "My name refers to Gaul, an ancient name connected with France.",
            ),
            "Gallium was discovered in 1875, several years after Mendeleev predicted an element with closely matching properties. Its low melting point is striking, but it should not be treated as a hand-melting toy because it can damage other metals.",
        ),
        ScienceMystery(
            "cern", MysteryCategory.PLACE, "CERN",
            listOf(
                "I sit near the border between Switzerland and France.",
                "Scientists from many countries work here together.",
                "A famous circular machine lies underground beneath me.",
                "The World Wide Web began here as a way to share information.",
                "My Large Hadron Collider helped reveal the Higgs boson.",
            ),
            "CERN is the European laboratory for particle physics and the home of the Large Hadron Collider. Its experiments investigate the fundamental particles and forces that make up the universe.",
        ),
        ScienceMystery(
            "penicillin", MysteryCategory.DISCOVERY, "Penicillin",
            listOf(
                "My story began with mould growing in a laboratory dish.",
                "I stop susceptible bacteria from building strong cell walls.",
                "Alexander Fleming noticed my antibacterial effect in 1928.",
                "Other researchers later learned how to purify and mass-produce me.",
                "I became one of the earliest widely used antibiotics.",
            ),
            "Fleming observed that a Penicillium mould inhibited bacteria, but turning that observation into a medicine required major work by teams including Howard Florey and Ernst Chain. Penicillin transformed the treatment of bacterial infections, although resistance means antibiotics must be used carefully.",
        ),
        ScienceMystery(
            "spectrometer", MysteryCategory.INSTRUMENT, "Spectrometer",
            listOf(
                "I separate a signal into a spectrum.",
                "My results often appear as peaks or coloured lines.",
                "I can help identify a substance without seeing its individual atoms.",
                "Different versions study light, mass or nuclear environments.",
                "Chemists use me to infer composition and molecular structure.",
            ),
            "A spectrometer measures how a signal is distributed across quantities such as wavelength, frequency or mass-to-charge ratio. Spectra act like evidence-rich fingerprints that help scientists identify and study matter.",
        ),
        ScienceMystery(
            "dorothy_hodgkin", MysteryCategory.SCIENTIST, "Dorothy Hodgkin",
            listOf(
                "I used patterns made when X-rays passed through crystals.",
                "I determined the structures of several important biological molecules.",
                "One of my most famous targets was vitamin B₁₂.",
                "I also worked out the structure of penicillin and later insulin.",
                "I received the 1964 Nobel Prize in Chemistry.",
            ),
            "Dorothy Crowfoot Hodgkin pioneered the use of X-ray crystallography to determine complex biochemical structures. Her results made the invisible three-dimensional architecture of medicines and biomolecules scientifically testable.",
        ),
        ScienceMystery(
            "neon", MysteryCategory.ELEMENT, "Neon",
            listOf(
                "I am a gas present only in tiny amounts in Earth’s atmosphere.",
                "My atoms are unusually reluctant to form chemical bonds.",
                "My atomic number is 10.",
                "An electrical discharge makes me glow orange-red.",
                "My name became shorthand for a whole style of illuminated sign.",
            ),
            "Neon is a noble gas discovered in 1898 during the study of liquefied air. Pure neon produces an orange-red discharge, while many so-called neon signs use other gases or coatings to create different colours.",
        ),
        ScienceMystery(
            "royal_institution", MysteryCategory.PLACE, "Royal Institution",
            listOf(
                "I opened in London near the end of the eighteenth century.",
                "Public demonstrations have always been central to my identity.",
                "Humphry Davy isolated several elements while working here.",
                "Michael Faraday carried out major electrical experiments here.",
                "My Christmas Lectures bring science to young audiences.",
            ),
            "The Royal Institution has combined scientific research with public communication since 1799. Its laboratories are associated with discoveries by Humphry Davy and Michael Faraday, while its Christmas Lectures remain a celebrated science tradition.",
        ),
        ScienceMystery(
            "x_rays", MysteryCategory.DISCOVERY, "X Rays",
            listOf(
                "I can pass through soft tissue more readily than through bone.",
                "I was noticed while experimenting with electrical discharge tubes.",
                "My discoverer used an unknown quantity as my name.",
                "An early image showed the bones and ring of a human hand.",
                "Wilhelm Röntgen reported me in 1895.",
            ),
            "X-rays are high-energy electromagnetic radiation first reported by Wilhelm Röntgen in 1895. They quickly became important for medical imaging and later helped reveal structures from crystals to DNA.",
        ),
        ScienceMystery(
            "geiger_counter", MysteryCategory.INSTRUMENT, "Geiger Counter",
            listOf(
                "I respond to ionising radiation.",
                "Each detected event can produce a familiar click.",
                "A gas-filled tube is at the heart of my classic design.",
                "I count events but do not precisely identify every radiation energy.",
                "My name includes that of physicist Hans Geiger.",
            ),
            "A Geiger counter uses a Geiger–Müller tube to detect ionising particles or photons through electrical pulses. It is excellent for surveying radiation, although more specialised detectors are needed for detailed energy measurements.",
        ),
        ScienceMystery(
            "dmitri_mendeleev", MysteryCategory.SCIENTIST, "Dmitri Mendeleev",
            listOf(
                "I was born in Siberia in 1834.",
                "I arranged known elements so repeating chemical patterns became visible.",
                "I deliberately left gaps where evidence suggested elements were missing.",
                "My predictions included properties later matched by gallium and germanium.",
                "My name is inseparable from the periodic table.",
            ),
            "Dmitri Mendeleev published a highly influential periodic classification in 1869 and used it to predict undiscovered elements. The modern table is ordered by atomic number, but its repeating chemical patterns preserve the central insight of his work.",
        ),
        ScienceMystery(
            "mercury", MysteryCategory.ELEMENT, "Mercury",
            listOf(
                "I am a metal that is liquid at ordinary room temperature.",
                "My atomic number is 80.",
                "My chemical symbol, Hg, comes from the name hydrargyrum.",
                "I was once common in thermometers and barometers.",
                "My vapour and many of my compounds are toxic.",
            ),
            "Mercury is a dense, silvery metal whose unusually low melting point keeps it liquid at room temperature. Because mercury exposure can damage the nervous system, safer alternatives have replaced it in many instruments and products.",
        ),
        ScienceMystery(
            "los_alamos", MysteryCategory.PLACE, "Los Alamos",
            listOf(
                "I am located high in the mountains of New Mexico.",
                "A secret wartime laboratory was established here in 1943.",
                "J. Robert Oppenheimer served as my first scientific director.",
                "My early work was a central part of the Manhattan Project.",
                "I remain home to a major United States national laboratory.",
            ),
            "Los Alamos National Laboratory grew from the wartime laboratory that designed the first nuclear weapons. Today its research spans national security, materials, computing, energy and fundamental science, while its origins demand careful historical and ethical study.",
        ),
        ScienceMystery(
            "radioactivity", MysteryCategory.DISCOVERY, "Radioactivity",
            listOf(
                "My first clear evidence came from uranium salts affecting a photographic plate.",
                "Henri Becquerel reported that observation in 1896.",
                "Marie Curie introduced the word used to describe me.",
                "I occur when unstable atomic nuclei release particles or energy.",
                "I can be useful in medicine, dating and power generation, but exposure must be controlled.",
            ),
            "Radioactivity is the spontaneous transformation of unstable nuclei accompanied by ionising radiation. Research by Becquerel, Marie Curie, Pierre Curie and many others revealed that atoms are not indivisible and created powerful scientific and medical tools.",
        ),
        ScienceMystery(
            "microscope", MysteryCategory.INSTRUMENT, "Microscope",
            listOf(
                "I reveal details too small for unaided human eyes.",
                "Many versions of me use lenses and visible light.",
                "My useful performance depends on resolution, not magnification alone.",
                "Robert Hooke used an early version of me when describing cells in cork.",
                "Electron versions can resolve much smaller structures than optical ones.",
            ),
            "A microscope forms enlarged, resolved images of structures that are otherwise difficult or impossible to see. Different designs use light, electrons or scanning probes, allowing scientists to study subjects from living cells to individual atoms.",
        ),
        ScienceMystery(
            "antoine_lavoisier", MysteryCategory.SCIENTIST, "Antoine Lavoisier",
            listOf(
                "I was a French scientist born in 1743.",
                "Careful weighing was central to my experiments.",
                "I helped replace the phlogiston explanation of combustion.",
                "I named oxygen and hydrogen and helped reform chemical language.",
                "I am strongly associated with conservation of mass in chemical reactions.",
            ),
            "Antoine Lavoisier made quantitative measurement central to chemistry and helped explain combustion using oxygen. His systematic language and experiments contributed greatly to modern chemistry, although scientific understanding of mass and reactions has continued to develop.",
        ),
        ScienceMystery(
            "tungsten", MysteryCategory.ELEMENT, "Tungsten",
            listOf(
                "I have the highest melting point of any pure metal.",
                "My atomic number is 74.",
                "My symbol W comes from the name wolfram.",
                "I was widely used for incandescent lamp filaments.",
                "My very hard carbide is used in cutting and drilling tools.",
            ),
            "Tungsten is a dense, exceptionally heat-resistant transition metal. Its high melting point and strong carbide compounds make it valuable in high-temperature components, electrical contacts and wear-resistant tools.",
        ),
        ScienceMystery(
            "cavendish_laboratory", MysteryCategory.PLACE, "Cavendish Laboratory",
            listOf(
                "I am a physics laboratory belonging to the University of Cambridge.",
                "I opened in the nineteenth century under James Clerk Maxwell.",
                "J. J. Thomson discovered the electron while leading me.",
                "Ernest Rutherford carried out important work on atomic structure here.",
                "Research connected with the structure of DNA also took place within my walls.",
            ),
            "The Cavendish Laboratory was founded at Cambridge in 1874 and has been associated with landmark work in atomic, nuclear and molecular science. Its history includes the electron, the neutron and crucial research leading to the DNA double-helix model.",
        ),
        ScienceMystery(
            "electron", MysteryCategory.DISCOVERY, "Electron",
            listOf(
                "I carry negative electric charge.",
                "I am found around atomic nuclei but am not made of known smaller components.",
                "Cathode-ray experiments provided decisive evidence for me.",
                "J. J. Thomson measured my charge-to-mass ratio in 1897.",
                "My movement through materials is central to electricity and electronics.",
            ),
            "The electron is an elementary particle with negative electric charge and a key constituent of atoms. J. J. Thomson's cathode-ray measurements showed that these particles were far lighter than atoms, overturning the idea that atoms were indivisible.",
        ),
        ScienceMystery(
            "calorimeter", MysteryCategory.INSTRUMENT, "Calorimeter",
            listOf(
                "I help measure energy transferred as heat.",
                "Temperature change is one of the observations used with me.",
                "Insulation helps reduce unwanted exchange with the surroundings.",
                "A bomb version of me studies combustion at constant volume.",
                "Chemists use me to investigate reactions and physical changes.",
            ),
            "A calorimeter measures heat transfer by relating observed temperature changes to the heat capacities of a controlled system. Different calorimeter designs are used for reactions, phase changes, foods and materials.",
        ),
        ScienceMystery(
            "linus_pauling", MysteryCategory.SCIENTIST, "Linus Pauling",
            listOf(
                "I used quantum ideas to explain chemical bonding.",
                "A scale bearing my name compares electronegativity.",
                "I proposed important protein structures including the alpha helix.",
                "I campaigned publicly against nuclear weapons testing.",
                "I received unshared Nobel Prizes in both Chemistry and Peace.",
            ),
            "Linus Pauling transformed chemists' understanding of bonds, molecular shapes and protein structure. He also became a prominent peace campaigner and remains the only person awarded two unshared Nobel Prizes.",
        ),
        ScienceMystery(
            "bromine", MysteryCategory.ELEMENT, "Bromine",
            listOf(
                "I am one of only two elements that are liquid near room temperature.",
                "My liquid and vapour are reddish-brown.",
                "My atomic number is 35 and I belong to the halogens.",
                "My name comes from a Greek word connected with a strong smell.",
                "My compounds have been used in photography and flame retardants.",
            ),
            "Bromine is a reactive halogen that normally exists as diatomic Br₂ and produces corrosive, toxic vapour. Bromide compounds occur naturally in seawater and have uses ranging from specialised medicines to industrial chemistry.",
        ),
        ScienceMystery(
            "royal_observatory", MysteryCategory.PLACE, "Royal Observatory",
            listOf(
                "I was founded in London in 1675 to improve astronomical observations for navigation.",
                "John Flamsteed became my first Astronomer Royal.",
                "A line through my grounds became longitude zero.",
                "The initials GMT connect me with the history of world timekeeping.",
                "Visitors can stand across my famous Prime Meridian at Greenwich.",
            ),
            "The Royal Observatory at Greenwich was founded to improve astronomy and navigation. Its meridian became the international reference for zero longitude, while its work helped connect precise observation, maps and timekeeping.",
        ),
        ScienceMystery(
            "dna_structure", MysteryCategory.DISCOVERY, "DNA Structure",
            listOf(
                "I explain how a biological information molecule can be copied.",
                "My repeating backbone lies outside while paired bases point inward.",
                "X-ray diffraction data were crucial evidence for my dimensions and shape.",
                "Rosalind Franklin and Maurice Wilkins produced important experimental evidence.",
                "Watson and Crick proposed my double-helix model in 1953.",
            ),
            "The double-helical structure of DNA emerged from chemical knowledge, model building and X-ray diffraction evidence, including crucial work by Rosalind Franklin and Maurice Wilkins. The 1953 model by James Watson and Francis Crick explained complementary base pairing and suggested a mechanism for copying genetic information.",
        ),
        ScienceMystery(
            "bunsen_burner", MysteryCategory.INSTRUMENT, "Bunsen Burner",
            listOf(
                "I produce a controllable flame in the laboratory.",
                "I mix a fuel gas with air before combustion.",
                "Opening my air hole usually creates a hotter blue flame.",
                "My collar helps regulate the air entering my barrel.",
                "My name honours the chemist Robert Bunsen.",
            ),
            "A Bunsen burner mixes gas with controlled amounts of air to produce flames suited to heating and flame tests. Robert Bunsen popularised the design with instrument maker Peter Desaga, building on earlier gas-burner principles.",
        ),
        ScienceMystery(
            "michael_faraday", MysteryCategory.SCIENTIST, "Michael Faraday",
            listOf(
                "I discovered benzene in 1825, isolating it from the oily residue left by illuminating gas.",
                "I introduced the terms electrode, anode, cathode and ion, with help from William Whewell.",
                "I started out as a bookbinder's apprentice before becoming assistant to Humphry Davy.",
                "I worked out the laws of electrolysis and began the Royal Institution's Christmas Lectures for young people.",
                "I discovered electromagnetic induction, and the unit of capacitance, the farad, is named after me.",
            ),
            "Michael Faraday rose from a poor London family to become one of the greatest experimental scientists of the nineteenth century. His work on electrolysis and electromagnetic induction laid the foundations of electrochemistry and of the electric generator.",
        ),
        ScienceMystery(
            "hydrogen", MysteryCategory.ELEMENT, "Hydrogen",
            listOf(
                "I make up roughly three quarters of all the ordinary matter in the universe by mass.",
                "The most common form of my atom has no neutrons at all, just one proton and one electron.",
                "My atomic number is 1.",
                "When I burn in oxygen, the only product is water.",
                "I am the lightest element of all and sit first on the periodic table.",
            ),
            "Henry Cavendish identified this gas as a distinct substance in 1766 and called it inflammable air. Stars like the Sun shine by fusing it into helium deep in their cores.",
        ),
        ScienceMystery(
            "jodrell_bank", MysteryCategory.PLACE, "Jodrell Bank",
            listOf(
                "I began in 1945 when a physicist brought surplus wartime radar equipment to a university botany site.",
                "My giant dish tracked the rocket that carried Sputnik 1 into orbit in 1957.",
                "I was named a UNESCO World Heritage Site in 2019.",
                "My great white dish is named after Sir Bernard Lovell.",
                "I am the University of Manchester's radio telescope site in the Cheshire countryside.",
            ),
            "Bernard Lovell set up radio astronomy here after the Second World War, and his giant steerable dish became famous when it tracked early space rockets. The site is still a working radio observatory and a UNESCO World Heritage Site.",
        ),
        ScienceMystery(
            "nylon", MysteryCategory.DISCOVERY, "Nylon",
            listOf(
                "I was first made in 1935 in a DuPont laboratory.",
                "My chemist inventor was Wallace Carothers.",
                "I am a polyamide formed by condensation polymerisation.",
                "Women queued for stockings made from me when they went on general sale in 1940.",
                "I am a strong synthetic fibre used in tights, ropes and toothbrush bristles.",
            ),
            "Wallace Carothers and his team at DuPont made the first nylon in 1935 while studying long chain molecules. Nylon stockings went on sale in 1940, and the fibre soon replaced silk in parachutes during the Second World War.",
        ),
        ScienceMystery(
            "burette", MysteryCategory.INSTRUMENT, "Burette",
            listOf(
                "My scale reads downwards from zero at the top, so my reading rises as liquid leaves me.",
                "I am usually read to the nearest 0.05 cubic centimetres, looking at the bottom of the meniscus at eye level.",
                "A tap near my lower end lets you add liquid one drop at a time.",
                "I am a long graduated glass tube, usually holding 50 cubic centimetres, clamped upright on a stand.",
                "I deliver the solution during a titration until the indicator changes colour.",
            ),
            "An early version was described by French chemist François Antoine Henri Descroizilles in 1791. Joseph Louis Gay-Lussac later refined the design and popularised its name.",
        ),
        ScienceMystery(
            "rosalind_franklin", MysteryCategory.SCIENTIST, "Rosalind Franklin",
            listOf(
                "During the Second World War I studied the porosity and structure of coal.",
                "I later studied the structure of tobacco mosaic virus with Aaron Klug at Birkbeck College.",
                "I used X-ray diffraction to study DNA fibres at King's College London.",
                "My student Raymond Gosling and I produced the famous X-ray image known as Photo 51.",
                "My data helped Watson and Crick build their double helix model of DNA, but I died in 1958 before the Nobel Prize was awarded.",
            ),
            "Rosalind Franklin was a British chemist and X-ray crystallographer whose images of DNA revealed its helical shape. Her careful measurements were crucial to solving the double helix, and she also made important discoveries about coal and viruses.",
        ),
        ScienceMystery(
            "helium", MysteryCategory.ELEMENT, "Helium",
            listOf(
                "I was spotted in the light of the Sun during an eclipse in 1868, years before anyone found me on Earth.",
                "On Earth I collect underground, produced by the alpha decay of radioactive elements.",
                "My atomic number is 2.",
                "I will not freeze at normal pressure, even when cooled almost to absolute zero.",
                "I make party balloons float and turn your voice squeaky when you breathe me in.",
            ),
            "This gas takes its name from helios, the Greek word for the Sun, because it was first detected in sunlight. Its extremely low boiling point makes it the coolant of choice for the superconducting magnets in MRI scanners.",
        ),
        ScienceMystery(
            "bell_labs", MysteryCategory.PLACE, "Bell Labs",
            listOf(
                "Claude Shannon published his founding paper on information theory while working for me.",
                "Penzias and Wilson detected the cosmic microwave background with my horn antenna in New Jersey.",
                "The Unix operating system and the C programming language were created within my walls.",
                "Bardeen, Brattain and Shockley built the first transistor here in 1947.",
                "I am the famous research arm of the old AT&T telephone company, named after the inventor of the telephone.",
            ),
            "This industrial research laboratory produced the transistor, information theory and Unix, and its scientists won several Nobel Prizes. Its story shows how a company laboratory could change both physics and everyday technology.",
        ),
        ScienceMystery(
            "teflon", MysteryCategory.DISCOVERY, "Teflon",
            listOf(
                "I was found by accident in 1938 inside a gas cylinder that seemed to be empty.",
                "Roy Plunkett discovered me while working on refrigerant gases at DuPont.",
                "My chemical name is polytetrafluoroethylene, or PTFE.",
                "Almost nothing sticks to me, and I have a very low coefficient of friction.",
                "I am the slippery coating on non-stick frying pans.",
            ),
            "In 1938 Roy Plunkett opened a cylinder of tetrafluoroethylene gas and found that it had turned into a waxy white solid. The new polymer was extremely slippery and unreactive, and it was later sold as Teflon.",
        ),
        ScienceMystery(
            "pipette", MysteryCategory.INSTRUMENT, "Pipette",
            listOf(
                "My name comes from the French for a small pipe.",
                "My volumetric version has a bulb in the middle and a single ring mark on my narrow stem.",
                "You must never suck liquid into me by mouth, because a safety filler does that job.",
                "I transfer one exact volume, such as 25.00 cubic centimetres, into a flask.",
                "I am the slim glass tube used to move a precise volume of solution before a titration.",
            ),
            "Mouth suction was routine in laboratories until the 20th century, when rubber bulbs and safety fillers replaced it to stop people swallowing toxic or infectious liquids. Modern micro versions with disposable plastic tips can handle volumes as small as a microlitre.",
        ),
        ScienceMystery(
            "humphry_davy", MysteryCategory.SCIENTIST, "Humphry Davy",
            listOf(
                "As a young man in Bristol I experimented on myself by breathing nitrous oxide, known as laughing gas.",
                "I showed that chlorine is an element and gave it its name.",
                "In 1807 I used electrolysis to isolate potassium and sodium for the first time.",
                "I hired a young bookbinder called Michael Faraday as my assistant at the Royal Institution.",
                "I invented a safety lamp that let coal miners work without igniting methane.",
            ),
            "Humphry Davy was a Cornish chemist who used the newly invented electric battery to split compounds and discover several new elements. His miners' safety lamp saved many lives, and he gave Michael Faraday his start in science.",
        ),
        ScienceMystery(
            "lithium", MysteryCategory.ELEMENT, "Lithium",
            listOf(
                "I am so light that I float not only on water but also on oil.",
                "When my compounds are held in a flame, they colour it a deep crimson red.",
                "My atomic number is 3.",
                "Doctors use one of my salts to help treat bipolar disorder.",
                "I am the lightest metal, and rechargeable batteries in phones and electric cars are named after me.",
            ),
            "This soft alkali metal was discovered in 1817 in a mineral from a Swedish island, and its name comes from the Greek word for stone. Demand for it has soared because its ions shuttle back and forth inside modern rechargeable batteries.",
        ),
        ScienceMystery(
            "mount_wilson", MysteryCategory.PLACE, "Mount Wilson",
            listOf(
                "I sit on a San Gabriel summit named after an early mayor of Los Angeles.",
                "George Ellery Hale founded my observatory in 1904.",
                "My 100-inch Hooker telescope was the largest in the world for about three decades.",
                "Edwin Hubble used my telescope to show that the Andromeda nebula lies far beyond the Milky Way.",
                "I am a Californian observatory where evidence for the expanding universe was gathered.",
            ),
            "Edwin Hubble used the great Hooker telescope here in the 1920s to prove that other galaxies exist and that the universe is expanding. The observatory looks down over Los Angeles, whose growing city lights later made observing harder.",
        ),
        ScienceMystery(
            "periodic_table", MysteryCategory.DISCOVERY, "Periodic Table",
            listOf(
                "My 1869 version left gaps for elements nobody had found yet.",
                "My predictions for eka-aluminium and eka-silicon came true when gallium and germanium were discovered.",
                "Dmitri Mendeleev is usually credited with creating me.",
                "I arrange the elements by atomic number in rows and columns called groups.",
                "Hydrogen sits in my top left corner, and the noble gases fill my far right column.",
            ),
            "In 1869 Dmitri Mendeleev arranged the known elements by atomic weight and grouped those with similar properties together. He boldly left gaps for undiscovered elements, and when gallium and germanium were found they matched his predictions closely.",
        ),
        ScienceMystery(
            "conical_flask", MysteryCategory.INSTRUMENT, "Conical Flask",
            listOf(
                "I am often named after the German chemist Emil Erlenmeyer, who introduced me in the 1860s.",
                "My sloping sides mean liquid is unlikely to splash out when you swirl me.",
                "My narrow neck can be closed with a bung, and my flat base lets me stand on a bench.",
                "In a titration, I hold the solution being analysed beneath the burette.",
                "I am a flat-bottomed glass container with a narrow neck and a cone-shaped body.",
            ),
            "Emil Erlenmeyer introduced the design in the 1860s, and many countries still call it by his name. Its shape makes it ideal for swirling, heating and growing microbes without losing liquid.",
        ),
        ScienceMystery(
            "john_dalton", MysteryCategory.SCIENTIST, "John Dalton",
            listOf(
                "I kept daily weather records in Manchester for more than fifty years.",
                "I was a Quaker schoolteacher from Cumberland in the north of England.",
                "I wrote one of the first scientific descriptions of colour blindness, a condition I had myself.",
                "I proposed the law of partial pressures for mixtures of gases.",
                "I proposed that each element is made of its own kind of tiny indivisible atom with a characteristic weight.",
            ),
            "John Dalton was an English chemist and physicist who revived the ancient idea of atoms and turned it into a working scientific theory. His atomic theory explained why elements combine in fixed proportions and became the foundation of modern chemistry.",
        ),
        ScienceMystery(
            "carbon", MysteryCategory.ELEMENT, "Carbon",
            listOf(
                "Sixty of my atoms can join into a hollow ball shaped like a football.",
                "One of my radioactive isotopes lets scientists date ancient bones, wood and cloth.",
                "My atomic number is 6.",
                "Both sparkling diamond and soft pencil graphite are made entirely of me.",
                "I am the backbone of every organic molecule, so all known life is based on me.",
            ),
            "Its atoms can bond to each other in long chains and rings, which is why it forms more compounds than almost any other element. The football shaped molecule buckminsterfullerene was discovered in 1985 and earned its discoverers a Nobel Prize.",
        ),
        ScienceMystery(
            "arecibo_observatory", MysteryCategory.PLACE, "Arecibo Observatory",
            listOf(
                "Radio data from me revealed the first confirmed planets outside the solar system, orbiting a pulsar, in 1992.",
                "Hulse and Taylor found their Nobel Prize winning binary pulsar with my dish in 1974.",
                "In 1974 a coded radio message was beamed from me towards the star cluster M13.",
                "My huge dish sat in a natural sinkhole and appeared in the James Bond film GoldenEye.",
                "I was a giant radio telescope in Puerto Rico that collapsed in 2020.",
            ),
            "For decades this was one of the largest single-dish radio telescopes on Earth, used to study pulsars, planets and the upper atmosphere. Its platform fell into the dish in December 2020 after supporting cables failed.",
        ),
        ScienceMystery(
            "bakelite", MysteryCategory.DISCOVERY, "Bakelite",
            listOf(
                "I was made by reacting phenol with formaldehyde under heat and pressure.",
                "My inventor had earlier sold a photographic paper called Velox to Kodak.",
                "I am often called the first fully synthetic plastic, created in 1907.",
                "Once set I cannot be melted again, because I am a thermosetting resin.",
                "I was used for old telephones, radios and light switches, and I am named after Leo Baekeland.",
            ),
            "Leo Baekeland was looking for a substitute for shellac when he reacted phenol with formaldehyde under controlled heat and pressure in 1907. The hard, heat resistant resin he made, Bakelite, launched the age of plastics.",
        ),
        ScienceMystery(
            "volumetric_flask", MysteryCategory.INSTRUMENT, "Volumetric Flask",
            listOf(
                "I am calibrated to contain an exact volume, not to deliver it.",
                "I have a single etched ring around my long, thin neck.",
                "You fill me until the bottom of the meniscus sits exactly on my line.",
                "Chemists use me to make up standard solutions of precisely known concentration.",
                "I am a pear-shaped glass vessel with a stopper, sold in exact sizes such as 250 cubic centimetres.",
            ),
            "Precise glassware like this is marked with its tolerance and the temperature at which it was calibrated, usually 20 degrees Celsius. Because liquids expand when warm, hot solutions should cool before being made up to the mark.",
        ),
        ScienceMystery(
            "robert_boyle", MysteryCategory.SCIENTIST, "Robert Boyle",
            listOf(
                "I was born at Lismore Castle in Ireland, a son of the Earl of Cork.",
                "I was one of the founding members of the Royal Society in London.",
                "I worked with my assistant Hooke to build an improved air pump.",
                "In 1661 I wrote The Sceptical Chymist, challenging older ideas about the elements.",
                "I showed that, at a fixed temperature, the pressure of a gas is inversely proportional to its volume.",
            ),
            "Robert Boyle was an Anglo-Irish natural philosopher who insisted that chemistry should be built on careful experiment. His law of gas pressure and volume is still taught today, and he is often called one of the founders of modern chemistry.",
        ),
        ScienceMystery(
            "nitrogen", MysteryCategory.ELEMENT, "Nitrogen",
            listOf(
                "The two atoms in my molecule are held by a triple bond that is very hard to break.",
                "The Haber process combines me with hydrogen to make ammonia for fertilisers.",
                "My atomic number is 7.",
                "Chefs pour me as a smoking liquid that boils at about minus 196 °C to make instant ice cream.",
                "I am the gas that makes up about 78 percent of the air you breathe.",
            ),
            "Daniel Rutherford isolated this gas in 1772 and noticed that it would not support burning or life. Plants cannot use it straight from the air, so they rely on bacteria and fertilisers to turn it into useful compounds.",
        ),
        ScienceMystery(
            "pasteur_institute", MysteryCategory.PLACE, "Pasteur Institute",
            listOf(
                "Researchers here first isolated the virus later named HIV in 1983.",
                "I was funded partly by a public subscription after the success of a rabies vaccine.",
                "I opened in Paris in 1888 as a centre for treating rabies and studying microbes.",
                "My founder is buried in a crypt inside my original building.",
                "I bear the name of the French chemist who developed a gentle heat treatment for milk and wine.",
            ),
            "This Paris research centre was founded after a famous rabies vaccine made its founder a national hero. Its scientists have since won several Nobel Prizes, including one for the discovery of HIV.",
        ),
        ScienceMystery(
            "vulcanised_rubber", MysteryCategory.DISCOVERY, "Vulcanised Rubber",
            listOf(
                "Thomas Hancock took out a British patent on me in the 1840s.",
                "Charles Goodyear discovered how to make me in 1839 by heating a mixture containing sulfur.",
                "Sulfur atoms form cross links between my long polymer chains.",
                "Unlike raw latex, I do not turn sticky in summer heat or brittle in winter cold.",
                "I am the tough material in car tyres, and my name comes from the Roman god of fire.",
            ),
            "Natural rubber went sticky when hot and cracked when cold until Charles Goodyear found in 1839 that heating it with sulfur made it stable. The treated material was named after Vulcan, the Roman god of fire, and made modern tyres possible.",
        ),
        ScienceMystery(
            "test_tube", MysteryCategory.INSTRUMENT, "Test Tube",
            listOf(
                "I am often made of borosilicate glass so that I survive rapid heating.",
                "When heating me, you should point my open end away from yourself and other people.",
                "I often stand in a rack, and you hold me with wooden tongs over a flame.",
                "I am used for small-scale reactions, such as adding acid to a metal to see whether it fizzes.",
                "I am a thin glass cylinder closed and rounded at one end, the classic symbol of a chemistry lab.",
            ),
            "This simple vessel became standard in the 19th century as chemists moved towards small-scale analysis. Its rounded bottom spreads heat evenly and makes it easy to clean.",
        ),
        ScienceMystery(
            "joseph_priestley", MysteryCategory.SCIENTIST, "Joseph Priestley",
            listOf(
                "I gave rubber its English name after noticing it could rub out pencil marks.",
                "I invented a way of making soda water by dissolving carbon dioxide in water.",
                "I was a dissenting minister whose home in Birmingham was burned by a rioting mob in 1791.",
                "In 1794 I emigrated to Pennsylvania in the United States.",
                "In 1774 I made oxygen by heating mercuric oxide, calling it dephlogisticated air.",
            ),
            "Joseph Priestley was an English clergyman and chemist who discovered several gases, most famously oxygen. Although he clung to the old phlogiston theory, his experiments helped Lavoisier transform chemistry.",
        ),
        ScienceMystery(
            "oxygen", MysteryCategory.ELEMENT, "Oxygen",
            listOf(
                "I am the most abundant element in Earth's crust by mass, locked up in rocks and minerals.",
                "A form of me with three atoms per molecule shields Earth from harmful ultraviolet light.",
                "My atomic number is 8.",
                "As a liquid I am pale blue and I am drawn towards a strong magnet.",
                "Your lungs take me from the air, and fires need me to keep burning.",
            ),
            "Carl Wilhelm Scheele and Joseph Priestley both prepared this gas in the 1770s, and Antoine Lavoisier gave it its name. Almost all of it in our atmosphere was released by photosynthesis in plants, algae and bacteria.",
        ),
        ScienceMystery(
            "down_house", MysteryCategory.PLACE, "Down House",
            listOf(
                "I have a gravel path around a strip of woodland that my famous resident called his thinking path.",
                "I am now cared for by English Heritage in the London Borough of Bromley.",
                "My owner kept pigeons and studied earthworms in my garden.",
                "On the Origin of Species was written in my study.",
                "I was the Kent home of Charles Darwin for 40 years.",
            ),
            "Charles Darwin moved here with his family in 1842 and carried out years of patient experiments in the house, garden and greenhouse. He wrote his great book on evolution by natural selection here and lived in the house until his death in 1882.",
        ),
        ScienceMystery(
            "mauveine", MysteryCategory.DISCOVERY, "Mauveine",
            listOf(
                "I was made in 1856 during an Easter holiday experiment in a home laboratory.",
                "My discoverer was actually trying to synthesise quinine to treat malaria.",
                "I was made from aniline, a compound obtained from coal tar.",
                "William Henry Perkin found me when he was just 18 years old.",
                "I am the first synthetic dye, a purple colour that became a fashion craze.",
            ),
            "In 1856 the teenage chemist William Henry Perkin tried to make quinine and instead produced a dark sludge that dyed silk a rich purple. He patented the dye, built a factory, and started the synthetic dye industry.",
        ),
        ScienceMystery(
            "beaker", MysteryCategory.INSTRUMENT, "Beaker",
            listOf(
                "My name comes from an old Norse word for a drinking cup.",
                "My volume markings are only approximate, so I am not used for precise measurements.",
                "A small lip on my rim helps you pour without dripping.",
                "I am a straight-sided cylindrical container with a flat bottom and an open top.",
                "I am the most common glass container in a school lab, often holding 100 or 250 cubic centimetres.",
            ),
            "The word comes from the Old Norse bikarr, meaning a cup. Laboratory versions are usually made of heat-resistant borosilicate glass or tough plastics such as polypropylene.",
        ),
        ScienceMystery(
            "amedeo_avogadro", MysteryCategory.SCIENTIST, "Amedeo Avogadro",
            listOf(
                "I trained and worked as a lawyer before turning to science.",
                "I became professor of physics at the University of Turin.",
                "My key idea was largely ignored until Cannizzaro championed it at the Karlsruhe Congress in 1860.",
                "In 1811 I proposed that equal volumes of gases at the same temperature and pressure contain equal numbers of molecules.",
                "The number of particles in one mole, about 6.02 times ten to the power 23, is named after me.",
            ),
            "Amedeo Avogadro was an Italian scientist who realised that gases are made of molecules and that equal volumes hold equal numbers of them. His hypothesis made it possible to work out correct atomic and molecular masses.",
        ),
        ScienceMystery(
            "fluorine", MysteryCategory.ELEMENT, "Fluorine",
            listOf(
                "I am the most electronegative element, pulling electrons harder than any other atom.",
                "I am so reactive that I can even force the noble gas xenon to form compounds.",
                "My atomic number is 9.",
                "The slippery coating on non-stick frying pans is a polymer built from carbon and me.",
                "Compounds of mine are added to toothpaste and some drinking water to protect teeth from decay.",
            ),
            "Several chemists were injured trying to isolate this pale yellow gas before Henri Moissan finally succeeded in 1886. He was awarded the Nobel Prize in Chemistry in 1906 partly for this achievement.",
        ),
        ScienceMystery(
            "bletchley_park", MysteryCategory.PLACE, "Bletchley Park",
            listOf(
                "Tommy Flowers' Colossus, an early programmable electronic computer, worked here.",
                "I am in Milton Keynes, Buckinghamshire, and I am now open to visitors.",
                "Electromechanical machines called bombes were used here to find daily cipher settings.",
                "Alan Turing worked here during the Second World War.",
                "I was the secret British codebreaking centre that cracked Enigma messages.",
            ),
            "Thousands of people worked in secret at this country estate to break enemy codes during the Second World War. Their work helped shorten the war and pushed forward the early development of computers.",
        ),
        ScienceMystery(
            "aspirin", MysteryCategory.DISCOVERY, "Aspirin",
            listOf(
                "Charles Gerhardt first prepared an impure form of me in 1853.",
                "Chemists at Bayer made a pure, stable form of me in 1897.",
                "My chemical name is acetylsalicylic acid.",
                "My story began with willow bark, which contains a related compound called salicin.",
                "I am a common painkiller, and small daily doses can reduce the risk of heart attacks.",
            ),
            "Willow bark had been used to ease pain and fever for centuries, and chemists traced its effect to salicylic acid. In 1897 chemists at Bayer made a gentler, stable form called acetylsalicylic acid and sold it as Aspirin from 1899.",
        ),
        ScienceMystery(
            "measuring_cylinder", MysteryCategory.INSTRUMENT, "Measuring Cylinder",
            listOf(
                "American chemists call me by a name that begins with the word graduated.",
                "I am more accurate than a beaker but less accurate than a burette or pipette.",
                "My tall, narrow shape makes small differences in volume easier to read on my scale.",
                "You read me at eye level, looking at the bottom of the curved meniscus.",
                "I am a tall graduated tube with a spout and a wide base, used to find the volume of a liquid.",
            ),
            "Many have a wide hexagonal base so they are harder to knock over and do not roll away if they fall. Choosing the smallest suitable size gives the most precise reading.",
        ),
        ScienceMystery(
            "fritz_haber", MysteryCategory.SCIENTIST, "Fritz Haber",
            listOf(
                "I left Germany in 1933 after the Nazis came to power.",
                "I led Germany's poison gas programme in the First World War, including the chlorine attack at Ypres.",
                "I received the Nobel Prize in Chemistry for 1918.",
                "Carl Bosch scaled up my laboratory method into a huge industrial process.",
                "I found a way to make ammonia directly from nitrogen and hydrogen gas, allowing fertilisers to be produced on a massive scale.",
            ),
            "Fritz Haber was a German chemist whose synthesis of ammonia made cheap fertilisers possible and helps feed billions of people. His legacy is troubled, because he also pioneered the use of poison gas as a weapon.",
        ),
        ScienceMystery(
            "sodium", MysteryCategory.ELEMENT, "Sodium",
            listOf(
                "I am a soft metal that can be cut with a knife and must be stored under oil.",
                "Street lamps filled with my vapour once bathed roads in a yellow orange glow.",
                "My atomic number is 11.",
                "Dropped into water, I fizz, melt into a ball and dart across the surface.",
                "When I combine with chlorine, I become ordinary table salt.",
            ),
            "Humphry Davy first isolated this metal in 1807 by passing electricity through molten caustic soda. Its ions are essential in the body for controlling water balance and carrying nerve signals.",
        ),
        ScienceMystery(
            "uraniborg", MysteryCategory.PLACE, "Uraniborg",
            listOf(
                "My name honours Urania, the muse of astronomy.",
                "My owner's precise measurements later helped Johannes Kepler work out the orbits of the planets.",
                "King Frederick II of Denmark gave an island to my builder in 1576.",
                "I stood on the island of Hven between Denmark and Sweden, and all my observations were made without telescopes.",
                "I was the castle observatory of the astronomer Tycho Brahe.",
            ),
            "Tycho Brahe built this observatory palace on an island and filled it with huge instruments for measuring star and planet positions by eye. His careful records allowed Kepler to discover that planets move in ellipses.",
        ),
        ScienceMystery(
            "radium", MysteryCategory.DISCOVERY, "Radium",
            listOf(
                "I was announced in December 1898, a few months after polonium.",
                "Tonnes of pitchblende were processed to isolate a tiny amount of my chloride.",
                "My symbol is Ra and my atomic number is 88.",
                "My name comes from the Latin word for ray.",
                "Marie and Pierre Curie discovered me, and I was once painted on watch dials to make them glow.",
            ),
            "Marie and Pierre Curie noticed that pitchblende was far more radioactive than its uranium content could explain. In 1898 they announced radium, and Marie Curie spent years processing tonnes of ore to isolate it.",
        ),
        ScienceMystery(
            "evaporating_basin", MysteryCategory.INSTRUMENT, "Evaporating Basin",
            listOf(
                "I am usually made of glazed porcelain so that I can be heated strongly.",
                "I am shallow and wide, which gives my contents a large surface area.",
                "I often sit on a gauze over a tripod, or on top of a water bath.",
                "Chemists use me to drive off a solvent and leave crystals of a salt behind.",
                "Heat salty water in me and the water escapes into the air, leaving the salt in my bowl.",
            ),
            "Making copper sulfate crystals in school usually involves heating the solution in one until it is saturated, then leaving it to cool. Heating all the way to dryness can make the salt spit, so the last stage is often left to happen slowly.",
        ),
        ScienceMystery(
            "alfred_nobel", MysteryCategory.SCIENTIST, "Alfred Nobel",
            listOf(
                "I was born in Stockholm but spent part of my childhood in St Petersburg.",
                "Late in life I bought the Swedish arms company Bofors.",
                "I patented a detonator, or blasting cap, to set off explosives safely.",
                "I made nitroglycerine safer to handle by soaking it into a porous earth called kieselguhr, creating dynamite.",
                "My will set up annual prizes in physics, chemistry, medicine, literature and peace.",
            ),
            "Alfred Nobel was a Swedish chemist and engineer who made a fortune from dynamite and other explosives. He left most of his wealth to fund the famous prizes that bear his name.",
        ),
        ScienceMystery(
            "magnesium", MysteryCategory.ELEMENT, "Magnesium",
            listOf(
                "My alloys are valued in cars and aircraft for being even lighter than aluminium.",
                "Epsom salts, used in relaxing baths, are a sulfate of mine.",
                "My atomic number is 12.",
                "An atom of me sits at the centre of every chlorophyll molecule in green plants.",
                "When ribbon of me is lit, it burns with a dazzling white flame you should not stare at.",
            ),
            "Joseph Black recognised it as an element in 1755, and Humphry Davy isolated the metal in 1808. Its brilliant white flame was once used for flash photography and is still used in flares and fireworks.",
        ),
        ScienceMystery(
            "galapagos_islands", MysteryCategory.PLACE, "Galapagos Islands",
            listOf(
                "I was among the first places listed as UNESCO World Heritage Sites in 1978.",
                "My marine iguanas are the only lizards that forage in the sea.",
                "Charles Darwin visited me aboard HMS Beagle in 1835.",
                "My finches and giant tortoises differ from one patch of land to the next.",
                "I am a volcanic archipelago in the Pacific Ocean belonging to Ecuador.",
            ),
            "Charles Darwin noticed that animals here differed slightly from place to place, which helped shape his ideas about evolution. The archipelago is now a protected national park and marine reserve.",
        ),
        ScienceMystery(
            "polonium", MysteryCategory.DISCOVERY, "Polonium",
            listOf(
                "I was announced in July 1898 as the first new element found by the Curies.",
                "I was tracked down by measuring the radioactivity of uranium ore.",
                "I am an intense emitter of alpha particles.",
                "My symbol is Po and my atomic number is 84.",
                "I am named after Marie Curie's homeland, Poland.",
            ),
            "While studying pitchblende, Marie and Pierre Curie separated a fraction far more radioactive than uranium itself. They announced the new element in July 1898 and named it polonium after Poland, Marie's homeland.",
        ),
        ScienceMystery(
            "crucible", MysteryCategory.INSTRUMENT, "Crucible",
            listOf(
                "Metalworkers have used versions of me for thousands of years to melt bronze and gold.",
                "I can be made of porcelain, alumina, graphite or platinum.",
                "You handle me with tongs because I get extremely hot.",
                "In school, magnesium ribbon is heated in me under a lid to find the formula of its oxide.",
                "I am a small heatproof cup that sits in a pipeclay triangle over a fierce flame.",
            ),
            "Because they withstand extreme temperatures, they are used to melt metals and to heat solids until their mass stops changing. The word is also used figuratively for a severe test that forges something new.",
        ),
        ScienceMystery(
            "ernest_rutherford", MysteryCategory.SCIENTIST, "Ernest Rutherford",
            listOf(
                "At McGill University, Frederick Soddy and I showed that radioactive decay turns one element into another.",
                "I identified and named alpha and beta radiation.",
                "I won the 1908 Nobel Prize in Chemistry, even though I thought of myself as a physicist.",
                "I was born in New Zealand and later led the Cavendish Laboratory in Cambridge.",
                "The gold foil experiment carried out under my direction led me to propose that atoms have a tiny dense nucleus.",
            ),
            "Ernest Rutherford was a New Zealand born physicist who discovered the atomic nucleus. His work on radioactivity showed that elements can change into one another, earning him a Nobel Prize in Chemistry.",
        ),
        ScienceMystery(
            "aluminium", MysteryCategory.ELEMENT, "Aluminium",
            listOf(
                "I was once so hard to extract that I was treated as a precious metal and capped the Washington Monument.",
                "I am the most abundant metal in Earth's crust.",
                "My atomic number is 13.",
                "I am extracted from bauxite ore using huge amounts of electricity.",
                "Drinks cans and kitchen foil are usually made from me.",
            ),
            "Until the Hall-Héroult electrolysis process was invented in 1886, this metal was expensive enough to be shown off at royal banquets. Today it is one of the most recycled materials, because recycling it uses only a small fraction of the energy needed to make it new.",
        ),
        ScienceMystery(
            "science_museum", MysteryCategory.PLACE, "Science Museum",
            listOf(
                "My collections grew out of the Great Exhibition of 1851 and were first shown in South Kensington in 1857.",
                "In 1991 my staff completed a working Difference Engine No. 2 built to Charles Babbage's design.",
                "I display the Apollo 10 command module.",
                "I stand on Exhibition Road in South Kensington, and entry to my main galleries is free.",
                "I am London's national collection of technology, engineering and medicine.",
            ),
            "This London institution grew from collections gathered after the Great Exhibition and now holds hundreds of thousands of objects. Its galleries trace inventions from early steam engines to spacecraft.",
        ),
        ScienceMystery(
            "insulin", MysteryCategory.DISCOVERY, "Insulin",
            listOf(
                "Frederick Sanger won a Nobel Prize for working out my amino acid sequence.",
                "Frederick Banting and Charles Best isolated me in Toronto in 1921.",
                "In 1922 a teenage boy called Leonard Thompson became the first person treated with me.",
                "I am a hormone made by the pancreas.",
                "People with type 1 diabetes inject me to control their blood sugar.",
            ),
            "Frederick Banting and Charles Best extracted insulin from the pancreas in Toronto in 1921, and with James Collip's help it was purified for use in people. Diabetes changed from a death sentence into a treatable condition almost overnight.",
        ),
        ScienceMystery(
            "separating_funnel", MysteryCategory.INSTRUMENT, "Separating Funnel",
            listOf(
                "I am often pear-shaped, with a stopper at the top and a tap at the bottom.",
                "I am used in liquid-liquid extraction to move a substance from one solvent into another.",
                "After shaking me, you must release the pressure by opening my tap.",
                "Liquids that do not mix form two layers inside me, with the denser one at the bottom.",
                "I let you drain off the lower layer of an oil and water mixture, one liquid at a time.",
            ),
            "Organic chemists use them daily to wash products and pull them out of water into solvents such as ethyl acetate. Venting is vital because volatile solvents build up pressure when shaken.",
        ),
        ScienceMystery(
            "lise_meitner", MysteryCategory.SCIENTIST, "Lise Meitner",
            listOf(
                "I was only the second woman to earn a doctorate in physics at the University of Vienna.",
                "With Otto Hahn I co-discovered a long-lived isotope of the element protactinium.",
                "In 1938 I fled Nazi Germany and settled in Sweden.",
                "With my nephew Otto Frisch I explained that uranium nuclei can split in two, a process we called fission.",
                "Element 109 is named after me, although the Nobel Prize for fission went to Otto Hahn alone.",
            ),
            "Lise Meitner was an Austrian born physicist who worked for decades with chemist Otto Hahn in Berlin. She provided the physical explanation of nuclear fission, and many regard her exclusion from the Nobel Prize as a great injustice.",
        ),
        ScienceMystery(
            "silicon", MysteryCategory.ELEMENT, "Silicon",
            listOf(
                "I am the second most abundant element in Earth's crust, after oxygen.",
                "Sand and quartz are made mostly of my dioxide.",
                "My atomic number is 14.",
                "As a semiconductor, I am the material at the heart of most computer chips and solar cells.",
                "A famous technology region in California is named after me.",
            ),
            "Jöns Jacob Berzelius is usually credited with isolating this element in 1824. Ultra pure crystals of it are sliced into thin wafers that carry billions of tiny transistors.",
        ),
        ScienceMystery(
            "natural_history_museum", MysteryCategory.PLACE, "Natural History Museum",
            listOf(
                "My terracotta building was designed by Alfred Waterhouse and opened in 1881.",
                "Richard Owen, who coined the word dinosaur, campaigned for my creation.",
                "A blue whale skeleton nicknamed Hope hangs in my Hintze Hall.",
                "For decades a Diplodocus cast nicknamed Dippy greeted my visitors.",
                "I am the South Kensington home of London's dinosaurs, fossils, minerals and animal specimens.",
            ),
            "Richard Owen argued that the British Museum's growing natural specimens needed a building of their own, and this cathedral-like home opened in 1881. Its scientists still study its vast collections to understand life on Earth.",
        ),
        ScienceMystery(
            "haber_process", MysteryCategory.DISCOVERY, "Haber Process",
            listOf(
                "I first worked on a tabletop scale in 1909.",
                "Carl Bosch scaled me up to industrial size at BASF.",
                "I use an iron catalyst, high pressure and a temperature of around 450 degrees Celsius.",
                "I combine nitrogen from the air with hydrogen in a reversible reaction.",
                "I am the industrial method for making ammonia, which feeds billions through fertilisers.",
            ),
            "In 1909 Fritz Haber showed that nitrogen and hydrogen could be combined into ammonia using high pressure and a catalyst. Carl Bosch turned it into a giant industrial process, and the fertilisers it makes now help feed about half the world.",
        ),
        ScienceMystery(
            "liebig_condenser", MysteryCategory.INSTRUMENT, "Liebig Condenser",
            listOf(
                "Christian Ehrenfried Weigel described an early version of me in 1771.",
                "I am named after a German chemist who popularised me, even though he did not invent me.",
                "I have an inner glass tube surrounded by an outer glass jacket.",
                "Cold water flows into my lower inlet and out of my upper outlet, against the flow of vapour.",
                "During distillation, I cool hot vapour so that it turns back into liquid.",
            ),
            "Justus von Liebig made the straight water-cooled design famous in the 19th century, although others had invented it earlier. Feeding water in at the bottom keeps the jacket full and makes cooling most efficient.",
        ),
        ScienceMystery(
            "ada_yonath", MysteryCategory.SCIENTIST, "Ada Yonath",
            listOf(
                "I was born in Jerusalem and grew up in a poor family.",
                "I helped pioneer cryo-crystallography, cooling protein crystals to reduce radiation damage.",
                "I work at the Weizmann Institute of Science in Israel.",
                "I spent many years crystallising ribosomes, the cell's protein factories, when many thought it impossible.",
                "In 2009 I became the first Israeli woman to win a Nobel Prize, for mapping the structure of the ribosome.",
            ),
            "Ada Yonath is an Israeli crystallographer who revealed the detailed structure of the ribosome. Her work shows how many antibiotics attack bacteria and earned her a share of the 2009 Nobel Prize in Chemistry.",
        ),
        ScienceMystery(
            "phosphorus", MysteryCategory.ELEMENT, "Phosphorus",
            listOf(
                "An alchemist discovered me in 1669 by boiling down large amounts of urine.",
                "My white form glows faintly in the dark and can catch fire by itself in air.",
                "My atomic number is 15.",
                "I am part of the backbone of DNA and of ATP, the energy carrier in your cells.",
                "My red form is in the striking strip on the side of a box of safety matches.",
            ),
            "Hennig Brand found this element while searching for the philosopher's stone, making it one of the first elements discovered by a known person. Its name means light bearer in Greek because of the eerie glow of its white form.",
        ),
        ScienceMystery(
            "kitt_peak", MysteryCategory.PLACE, "Kitt Peak",
            listOf(
                "My summit lies on land of the Tohono O'odham Nation, which leases it for astronomy.",
                "The Dark Energy Spectroscopic Instrument maps the universe from my Mayall telescope.",
                "I host the McMath-Pierce, long one of the largest solar telescopes in the world.",
                "I was chosen in 1958 as the site of a United States national observatory.",
                "I am an Arizona summit southwest of Tucson crowded with telescopes.",
            ),
            "This mountain in the Arizona desert became home to a national observatory in 1958 because of its dark, clear skies. Today it hosts many telescopes, including one mapping millions of galaxies to study dark energy.",
        ),
        ScienceMystery(
            "dynamite", MysteryCategory.DISCOVERY, "Dynamite",
            listOf(
                "I was patented in 1867.",
                "My inventor's younger brother Emil was killed in an explosion in 1864.",
                "I am nitroglycerine soaked into a porous earth called kieselguhr.",
                "My inventor later left his fortune to fund famous annual prizes.",
                "Alfred Nobel invented me as a safer explosive for mining and blasting.",
            ),
            "Nitroglycerine was powerful but dangerously unstable, and an explosion in 1864 killed Alfred Nobel's brother Emil. Nobel found that absorbing it into kieselguhr made a stable paste, which he patented as dynamite in 1867.",
        ),
        ScienceMystery(
            "desiccator", MysteryCategory.INSTRUMENT, "Desiccator",
            listOf(
                "Inside me there is often silica gel or anhydrous calcium chloride.",
                "My heavy glass lid has a ground rim that is greased to make an airtight seal.",
                "Some versions of me have a tap so that the air can be pumped out.",
                "Hot crucibles cool inside me so that they do not absorb moisture before weighing.",
                "I am a sealed glass container that keeps substances completely dry.",
            ),
            "The drying agent inside often contains an indicator that turns from blue to pink as it absorbs water, showing when it needs replacing. The lid is usually opened by sliding it sideways rather than lifting it.",
        ),
        ScienceMystery(
            "percy_julian", MysteryCategory.SCIENTIST, "Percy Julian",
            listOf(
                "I earned my doctorate in chemistry at the University of Vienna.",
                "In 1935 I made the first complete synthesis of physostigmine, a drug used to treat glaucoma.",
                "I developed a fire-fighting foam made from soya protein.",
                "I found ways to make steroid hormones such as progesterone and testosterone cheaply from soya beans.",
                "I was the first African American chemist elected to the US National Academy of Sciences.",
            ),
            "Percy Julian was an African American chemist who overcame racial barriers to become a leader in plant chemistry. His methods for making steroids cheaply from soya beans made important medicines widely available.",
        ),
        ScienceMystery(
            "sulfur", MysteryCategory.ELEMENT, "Sulfur",
            listOf(
                "Heating rubber with me in vulcanisation makes it tough enough for car tyres.",
                "Old texts, including the Bible, call me brimstone.",
                "My atomic number is 16.",
                "Some of my compounds give rotten eggs their foul smell.",
                "I am a bright yellow non-metal often found crusted around volcanic vents.",
            ),
            "This element has been known since ancient times and was burned to fumigate homes. Today most of it goes into making sulfuric acid, one of the most widely produced industrial chemicals.",
        ),
        ScienceMystery(
            "mauna_kea", MysteryCategory.PLACE, "Mauna Kea",
            listOf(
                "The planned Thirty Meter Telescope on my summit has been delayed by protests over sacred land.",
                "The twin Keck telescopes and Japan's Subaru telescope sit on my summit.",
                "Measured from my base on the ocean floor, I am taller than Mount Everest.",
                "My name means White Mountain in Hawaiian.",
                "I am a dormant volcano on Hawaii's Big Island topped with world-class telescopes.",
            ),
            "Its high, dry and dark summit makes this volcano one of the best places on Earth for astronomy. The mountain is also deeply sacred to Native Hawaiians, which has led to debate over new telescopes.",
        ),
        ScienceMystery(
            "superglue", MysteryCategory.DISCOVERY, "Superglue",
            listOf(
                "I was first stumbled upon in 1942 while chemists searched for clear plastic gun sights.",
                "Harry Coover and colleagues at Eastman Kodak recognised my value in 1951.",
                "I first went on sale in 1958 under the name Eastman 910.",
                "I am a cyanoacrylate that sets when it meets traces of water.",
                "I am a fast acting adhesive that can stick your fingers together in seconds.",
            ),
            "Harry Coover first rejected cyanoacrylates in 1942 because they stuck to everything they touched. In 1951 he realised that this was exactly what made them useful, and the instant adhesive went on sale in 1958.",
        ),
        ScienceMystery(
            "fume_cupboard", MysteryCategory.INSTRUMENT, "Fume Cupboard",
            listOf(
                "A fan draws air through me and out of the building.",
                "In the United States I am usually called a hood.",
                "My front is a sliding glass sash that you should keep as low as possible while working.",
                "Chemists use me when working with toxic gases such as chlorine.",
                "I am the ventilated, glass-fronted enclosure that stops harmful vapours reaching your lungs.",
            ),
            "Early versions in the 19th century relied on chimneys and the rising heat of a flame to draw air upwards. Modern ones are tested regularly to check the speed of the air flowing in through the opening.",
        ),
        ScienceMystery(
            "alice_ball", MysteryCategory.SCIENTIST, "Alice Ball",
            listOf(
                "I was born in Seattle in 1892.",
                "I was the first woman and the first African American to earn a master's degree at the College of Hawaii.",
                "I died at just 24 years old, before my work was published.",
                "Another chemist, Arthur Dean, published my method without crediting me.",
                "I made oil from the chaulmoogra tree injectable, creating the most effective leprosy treatment of its time.",
            ),
            "Alice Ball was an African American chemist who developed an injectable treatment for leprosy from chaulmoogra oil. Her credit was overlooked for decades, but her method is now named in her honour.",
        ),
        ScienceMystery(
            "chlorine", MysteryCategory.ELEMENT, "Chlorine",
            listOf(
                "Scheele first made me in 1774 but believed I was a compound containing oxygen.",
                "I was released as a poison gas on the battlefields of the First World War.",
                "My atomic number is 17.",
                "Joined with sodium, I become common table salt.",
                "I am a yellow green gas, and my compounds disinfect swimming pools and drinking water.",
            ),
            "Humphry Davy showed in 1810 that this gas was an element and named it after the Greek word for pale green. Adding it to drinking water has saved countless lives by killing the bacteria that cause diseases like cholera.",
        ),
        ScienceMystery(
            "karolinska_institute", MysteryCategory.PLACE, "Karolinska Institute",
            listOf(
                "I was founded in 1810 to train army surgeons after a war with Russia.",
                "My main campus is in Solna, on the northern edge of Stockholm.",
                "I am one of the largest centres of medical research in Europe.",
                "My Nobel Assembly chooses the laureates for physiology or medicine.",
                "I am Sweden's leading medical university, which announces the Nobel Prize in medicine each October.",
            ),
            "This Swedish medical university was set up to train army surgeons and grew into a world centre for medical research. Its Nobel Assembly selects the winners of the Nobel Prize in Physiology or Medicine.",
        ),
        ScienceMystery(
            "graphene", MysteryCategory.DISCOVERY, "Graphene",
            listOf(
                "I was isolated at the University of Manchester in 2004.",
                "Andre Geim and Konstantin Novoselov shared the 2010 Nobel Prize in Physics for work on me.",
                "I was first peeled off using ordinary sticky tape.",
                "I am a single layer of carbon atoms arranged in hexagons.",
                "Stack millions of my sheets together and you get the graphite in a pencil.",
            ),
            "Andre Geim and Konstantin Novoselov used sticky tape to peel graphite into thinner and thinner flakes until they had a layer just one atom thick. Their 2004 work on graphene won the 2010 Nobel Prize in Physics.",
        ),
        ScienceMystery(
            "centrifuge", MysteryCategory.INSTRUMENT, "Centrifuge",
            listOf(
                "I helped Meselson and Stahl show in 1958 that DNA copies itself semi-conservatively.",
                "Ultra versions of me can spin at more than 100,000 revolutions per minute.",
                "My speed is often given as a multiple of the force of gravity.",
                "I must always be balanced, with tubes of equal mass placed opposite each other.",
                "I spin samples very fast so that the denser parts are forced to the bottom of the tube.",
            ),
            "Theodor Svedberg built the first analytical ultra-fast version in the 1920s and won the 1926 Nobel Prize in Chemistry for his work on colloids. Today these machines separate blood cells, purify viruses and even enrich uranium.",
        ),
        ScienceMystery(
            "gertrude_elion", MysteryCategory.SCIENTIST, "Gertrude Elion",
            listOf(
                "I worked as a laboratory assistant and schoolteacher before getting a research job, and I never completed a PhD.",
                "I spent decades working with George Hitchings at the drug company Burroughs Wellcome.",
                "I developed azathioprine, a drug that helped make organ transplants possible.",
                "My team developed acyclovir, one of the first effective antiviral drugs.",
                "I shared the 1988 Nobel Prize in Physiology or Medicine for rational drug design.",
            ),
            "Gertrude Elion was an American biochemist and pharmacologist who designed drugs by studying how cells use nucleic acids. Her medicines treat leukaemia, gout, herpes and organ rejection.",
        ),
        ScienceMystery(
            "argon", MysteryCategory.ELEMENT, "Argon",
            listOf(
                "My name comes from the Greek word for lazy, because I hardly react with anything.",
                "Welders surround hot metal with me to keep oxygen away.",
                "My atomic number is 18.",
                "I am used to fill the gap in double glazed windows to reduce heat loss.",
                "I make up almost one percent of the air, more than any other noble gas.",
            ),
            "Lord Rayleigh and William Ramsay discovered this gas in 1894 after noticing that nitrogen taken from air was slightly denser than nitrogen made chemically. It became the first noble gas to be found.",
        ),
        ScienceMystery(
            "kennedy_space_center", MysteryCategory.PLACE, "Kennedy Space Center",
            listOf(
                "My Vehicle Assembly Building is one of the largest single-storey buildings by volume in the world.",
                "I sit on Merritt Island, beside the Atlantic coast of Florida.",
                "Every NASA shuttle launch lifted off from my pads.",
                "Apollo 11 began its journey to the Moon from my Launch Complex 39A.",
                "I am NASA's Florida launch site, named after a president assassinated in 1963.",
            ),
            "Apollo astronauts left here for the Moon, and the shuttle flew from here for thirty years. Its launch pads are now used by commercial rockets as well as NASA missions.",
        ),
        ScienceMystery(
            "buckminsterfullerene", MysteryCategory.DISCOVERY, "Buckminsterfullerene",
            listOf(
                "I was found in 1985 by firing a laser at graphite at Rice University.",
                "Harry Kroto, Robert Curl and Richard Smalley won the 1996 Nobel Prize in Chemistry for discovering me.",
                "My formula is C60, and I am a hollow cage of carbon atoms.",
                "My shape has 12 pentagons and 20 hexagons, just like a football.",
                "I am named after an architect famous for geodesic domes, and my nickname is the buckyball.",
            ),
            "In 1985 Harry Kroto, Robert Curl and Richard Smalley vaporised graphite with a laser and found a remarkably stable molecule of 60 carbon atoms. They named it after Buckminster Fuller, whose geodesic domes shared its football shape.",
        ),
        ScienceMystery(
            "gas_syringe", MysteryCategory.INSTRUMENT, "Gas Syringe",
            listOf(
                "My glass plunger moves freely, so the volume I record is at atmospheric pressure.",
                "I usually hold up to 100 cubic centimetres.",
                "I am joined by a delivery tube to a flask to follow the rate of a reaction.",
                "As marble chips react with acid, my plunger is pushed outwards.",
                "I am a large glass barrel and plunger that collects the carbon dioxide or hydrogen from a reaction so you can read its volume.",
            ),
            "It is often more accurate than collecting a gas over water, because gases such as carbon dioxide dissolve slightly in water. The glass plunger must be kept clean and dry so that it slides without sticking.",
        ),
        ScienceMystery(
            "stephanie_kwolek", MysteryCategory.SCIENTIST, "Stephanie Kwolek",
            listOf(
                "I hoped to study medicine but took a chemistry job to save money.",
                "I spent my whole research career working for the chemical company DuPont.",
                "I noticed that a cloudy, runny polymer solution could be spun into unusually strong fibres.",
                "Weight for weight, the fibre I invented is about five times stronger than steel.",
                "I invented Kevlar, which is used in bulletproof vests.",
            ),
            "Stephanie Kwolek was an American chemist who discovered a family of super strong synthetic fibres. Her invention, Kevlar, is used in body armour, helmets, ropes and tyres.",
        ),
        ScienceMystery(
            "potassium", MysteryCategory.ELEMENT, "Potassium",
            listOf(
                "My chemical symbol comes from kalium, an old Latin name for me.",
                "My compounds colour a flame a pale lilac.",
                "My atomic number is 19.",
                "My ions help your nerve cells send signals and your heart keep its rhythm.",
                "Bananas are famous for being a good source of me.",
            ),
            "Humphry Davy isolated this metal in 1807 from potash, making it the first metal isolated by electrolysis. It reacts so violently with water that the hydrogen released catches fire with a lilac flame.",
        ),
        ScienceMystery(
            "baikonur_cosmodrome", MysteryCategory.PLACE, "Baikonur Cosmodrome",
            listOf(
                "The town that serves me was long known as Leninsk.",
                "Russia leases me from Kazakhstan.",
                "Sputnik 1, the first artificial satellite, was launched from me in 1957.",
                "Yuri Gagarin began the first human spaceflight here in 1961.",
                "I am the Soviet-built rocket launch base on the Kazakh steppe.",
            ),
            "The Soviet Union launched both the first satellite and the first human into orbit from this remote steppe site. It is still used for crewed flights to the International Space Station.",
        ),
        ScienceMystery(
            "polythene", MysteryCategory.DISCOVERY, "Polythene",
            listOf(
                "I first appeared in 1933 as a white waxy solid at ICI in Northwich, Cheshire.",
                "Eric Fawcett and Reginald Gibson found me while reacting ethene with benzaldehyde at very high pressure.",
                "A trace of oxygen was later found to be the key to making me reliably.",
                "I insulated radar cables during the Second World War.",
                "I am the world's most common plastic, used for carrier bags and bottles.",
            ),
            "In 1933 ICI chemists Eric Fawcett and Reginald Gibson found a white waxy solid after an experiment with ethene at very high pressure. Repeat attempts were unreliable until a trace of oxygen was found to start the reaction, and polythene went into production in 1939.",
        ),
        ScienceMystery(
            "petri_dish", MysteryCategory.INSTRUMENT, "Petri Dish",
            listOf(
                "I am named after a German bacteriologist who worked as an assistant to Robert Koch.",
                "I was introduced in 1887.",
                "My lid is slightly wider than my base so that it rests loosely over the top.",
                "I am often filled with agar jelly to grow colonies of bacteria.",
                "I am the shallow, round, see-through plate with a lid used in microbiology.",
            ),
            "Julius Richard Petri described his shallow glass container in 1887 while working in Robert Koch's laboratory. Alexander Fleming noticed the effect of penicillin in 1928 when a mould killed bacteria growing on one.",
        ),
        ScienceMystery(
            "svante_arrhenius", MysteryCategory.SCIENTIST, "Svante Arrhenius",
            listOf(
                "My doctoral thesis at Uppsala was given a low grade by examiners who doubted its ideas.",
                "In 1896 I calculated that changing the amount of carbon dioxide in the air would change Earth's temperature.",
                "I proposed that salts break apart into charged ions when they dissolve in water.",
                "In 1903 I became the first Swede to win the Nobel Prize in Chemistry.",
                "My equation links the rate of a reaction to temperature and activation energy.",
            ),
            "Svante Arrhenius was a Swedish chemist who founded the theory of ions in solution and helped create physical chemistry. He was also one of the first to calculate how carbon dioxide affects the climate.",
        ),
        ScienceMystery(
            "calcium", MysteryCategory.ELEMENT, "Calcium",
            listOf(
                "I am the most abundant metal in the human body.",
                "Limestone, chalk and marble are all carbonates of mine.",
                "My atomic number is 20.",
                "My compounds give a flame an orange red colour.",
                "Milk is famous for supplying me to build strong bones and teeth.",
            ),
            "Humphry Davy isolated this metal in 1808, and its name comes from calx, the Latin word for lime. Shells, coral and eggshells are all built largely from its carbonate.",
        ),
        ScienceMystery(
            "oak_ridge", MysteryCategory.PLACE, "Oak Ridge",
            listOf(
                "Promethium was first identified here in 1945.",
                "Berkelium made in my reactor helped create element 117, named after my state.",
                "My X-10 Graphite Reactor was the world's second artificial nuclear reactor.",
                "My Y-12 and K-25 plants enriched uranium for the Manhattan Project.",
                "I am a secret city built in Tennessee during the Second World War.",
            ),
            "This town was built from scratch in 1942 to separate uranium for the Manhattan Project, and it did not appear on public maps at first. Its national laboratory now researches materials, energy and the making of rare isotopes.",
        ),
        ScienceMystery(
            "smallpox_vaccine", MysteryCategory.DISCOVERY, "Smallpox Vaccine",
            listOf(
                "In 1796 I was tested on an eight year old boy called James Phipps.",
                "Material for my first trial came from cowpox sores on the hand of milkmaid Sarah Nelmes.",
                "My name comes from the Latin word for cow.",
                "Edward Jenner developed me in Gloucestershire.",
                "Thanks to me, the World Health Organization declared a deadly disease eradicated in 1980.",
            ),
            "Edward Jenner noticed that milkmaids who had caught mild cowpox seemed protected from smallpox, and in 1796 he tested the idea on James Phipps. His method spread worldwide, and smallpox was declared eradicated in 1980.",
        ),
        ScienceMystery(
            "thermometer", MysteryCategory.INSTRUMENT, "Thermometer",
            listOf(
                "Galileo built an early open-air version of me known as a thermoscope.",
                "Daniel Gabriel Fahrenheit made a mercury version of me in 1714.",
                "Many school versions of me contain red-dyed alcohol instead of mercury.",
                "My liquid expands up a narrow capillary as I warm up.",
                "I tell you how hot or cold something is, in degrees Celsius.",
            ),
            "Anders Celsius proposed his 100-degree scale in 1742, originally with 0 as the boiling point of water and 100 as its freezing point. Mercury versions are being phased out because the metal is toxic.",
        ),
        ScienceMystery(
            "henry_cavendish", MysteryCategory.SCIENTIST, "Henry Cavendish",
            listOf(
                "I was an extremely shy and wealthy aristocrat who published only a small part of my work.",
                "Many of my electrical experiments stayed unpublished until James Clerk Maxwell edited them.",
                "I used a torsion balance to measure the density of the Earth.",
                "I showed that water is formed when hydrogen burns in air.",
                "In 1766 I identified hydrogen as a distinct substance, which I called inflammable air.",
            ),
            "Henry Cavendish was an English natural philosopher famous for the precision of his experiments. He discovered hydrogen, showed that water is a compound, and weighed the Earth.",
        ),
        ScienceMystery(
            "titanium", MysteryCategory.ELEMENT, "Titanium",
            listOf(
                "Most of me is extracted from my ore using magnesium in the Kroll process.",
                "My dioxide is the brilliant white pigment in paint, sunscreen and toothpaste.",
                "My atomic number is 22.",
                "I am about as strong as many steels but much lighter, so I am used in jet engines and aircraft.",
                "Surgeons use me for hip replacements and dental implants because the body tolerates me so well.",
            ),
            "Martin Heinrich Klaproth named this metal after the mighty giants of Greek mythology. A thin oxide layer forms on its surface and protects it from corrosion, even in seawater.",
        ),
        ScienceMystery(
            "fermilab", MysteryCategory.PLACE, "Fermilab",
            listOf(
                "A herd of American bison grazes on my prairie site.",
                "Leon Lederman's team discovered the bottom quark here in 1977.",
                "My Tevatron collider found the top quark in 1995.",
                "I am a United States particle physics laboratory in Batavia, Illinois.",
                "I am named after the Italian physicist who built the first nuclear reactor in Chicago.",
            ),
            "This American laboratory ran the Tevatron, once the most powerful particle collider in the world. Its scientists discovered the bottom and top quarks, and today it leads research on neutrinos.",
        ),
        ScienceMystery(
            "stainless_steel", MysteryCategory.DISCOVERY, "Stainless Steel",
            listOf(
                "Harry Brearley cast me in Sheffield in 1913.",
                "My inventor was searching for a better alloy for gun barrels.",
                "I resist corrosion because I contain at least about 10.5 percent chromium.",
                "A thin invisible layer of chromium oxide protects my surface.",
                "I am the shiny rust resistant alloy used for cutlery and kitchen sinks.",
            ),
            "Harry Brearley was testing steels for gun barrels in Sheffield in 1913 when he noticed that one containing chromium did not etch or rust. Sheffield cutlers soon used it, and stainless steel spread into kitchens, hospitals and buildings worldwide.",
        ),
        ScienceMystery(
            "barometer", MysteryCategory.INSTRUMENT, "Barometer",
            listOf(
                "Evangelista Torricelli invented me in 1643.",
                "My mercury column stands about 760 millimetres tall at sea level.",
                "Blaise Pascal had a version of me carried up the Puy de Dome to show my reading falls with height.",
                "An aneroid version of me uses a sealed metal capsule instead of a liquid.",
                "Weather forecasters use me to measure air pressure.",
            ),
            "Torricelli filled a glass tube with mercury and turned it upside down in a dish, showing that the weight of the air holds up the column. A falling reading often signals that stormy weather is on the way.",
        ),
        ScienceMystery(
            "louis_pasteur", MysteryCategory.SCIENTIST, "Louis Pasteur",
            listOf(
                "I separated mirror-image crystals of a tartrate salt by hand, discovering molecular chirality.",
                "I showed that fermentation is caused by living microorganisms.",
                "My swan-neck flask experiments helped disprove the idea of spontaneous generation.",
                "In 1885 my rabies vaccine was given to a boy named Joseph Meister.",
                "A heating process that kills microbes in milk and wine is named after me.",
            ),
            "Louis Pasteur was a French chemist and microbiologist whose work launched the germ theory of disease. His discoveries led to vaccines and to food safety methods that still save countless lives.",
        ),
        ScienceMystery(
            "iron", MysteryCategory.ELEMENT, "Iron",
            listOf(
                "Stars cannot release energy by fusing elements beyond me, so a giant star's core collapses once it fills with me.",
                "By mass, I am the most common element in the Earth as a whole, mostly in its core.",
                "My atomic number is 26.",
                "Haemoglobin in your red blood cells uses me to carry oxygen.",
                "I rust in damp air, and steel is made mostly of me.",
            ),
            "People were smelting this metal more than 3000 years ago, giving its name to a whole era of human history. The swirling molten form of it in Earth's outer core generates the planet's magnetic field.",
        ),
        ScienceMystery(
            "ytterby", MysteryCategory.PLACE, "Ytterby",
            listOf(
                "My quarry supplied feldspar and quartz to porcelain makers before chemists made me famous.",
                "I lie on the island of Resaro in the Stockholm archipelago.",
                "Johan Gadolin found a new earth, yttria, in a heavy black mineral from my quarry.",
                "Yttrium, ytterbium, terbium and erbium are all named after me.",
                "I am the Swedish village that has given its name to more chemical elements than any other place.",
            ),
            "Minerals from a small quarry in this Swedish village contained a whole family of rare earth elements unknown to science. Chemists named four elements after the village, and several more were first found in its rocks.",
        ),
        ScienceMystery(
            "atomic_nucleus", MysteryCategory.DISCOVERY, "Atomic Nucleus",
            listOf(
                "I was revealed when Hans Geiger and Ernest Marsden fired alpha particles at gold foil and a few bounced back.",
                "Ernest Rutherford announced me in 1911 to explain those results.",
                "I replaced the spread out positive charge of the plum pudding model.",
                "I hold nearly all of an atom's mass in a tiny space.",
                "I am the dense positive centre of an atom, made of protons and neutrons.",
            ),
            "When Geiger and Marsden fired alpha particles at thin gold foil, a few bounced almost straight back. Ernest Rutherford explained this in 1911 by proposing that an atom's positive charge and mass are packed into a tiny central nucleus.",
        ),
        ScienceMystery(
            "hydrometer", MysteryCategory.INSTRUMENT, "Hydrometer",
            listOf(
                "A letter from the bishop Synesius asked Hypatia of Alexandria to help build an early version of me.",
                "I float upright thanks to a weighted bulb at my lower end.",
                "I sink deeper in less dense liquids.",
                "Brewers use me to track how much sugar has been turned into alcohol.",
                "I measure the density of a liquid by how high I float in it.",
            ),
            "The deeper it floats, the less dense the liquid, which follows directly from the principle of buoyancy described by Archimedes. Winemakers compare readings before and after fermentation to estimate the alcohol content.",
        ),
        ScienceMystery(
            "kathleen_lonsdale", MysteryCategory.SCIENTIST, "Kathleen Lonsdale",
            listOf(
                "I was born in Newbridge, Ireland, the youngest of ten children.",
                "As a Quaker pacifist, I spent a month in Holloway Prison during the Second World War.",
                "In 1929 I used X-ray crystallography to prove that the benzene ring is flat.",
                "In 1945 I was one of the first two women elected as Fellows of the Royal Society.",
                "A rare hexagonal form of diamond found in meteorites is named after me.",
            ),
            "Kathleen Lonsdale was an Irish born crystallographer who proved that the benzene ring is flat. She broke barriers for women in science as one of the first female Fellows of the Royal Society.",
        ),
        ScienceMystery(
            "cobalt", MysteryCategory.ELEMENT, "Cobalt",
            listOf(
                "An atom of me sits at the centre of vitamin B12.",
                "A radioactive isotope of mine with mass number 60 has been used to treat cancer.",
                "My atomic number is 27.",
                "My compounds give glass and pottery a deep rich blue colour.",
                "My name comes from the German word for a goblin that miners blamed for troublesome ores.",
            ),
            "Georg Brandt identified this metal around 1735, showing that it, not bismuth, caused the blue colour in certain glasses. Today it is an important ingredient in many rechargeable battery cathodes.",
        ),
        ScienceMystery(
            "rothamsted", MysteryCategory.PLACE, "Rothamsted",
            listOf(
                "Ronald Fisher developed modern statistical methods for experiments while working here.",
                "My Broadbalk wheat experiment has been running since 1843.",
                "My founder made his fortune from a patented superphosphate fertiliser.",
                "I am one of the oldest agricultural research stations in the world.",
                "I am the agricultural research station in Harpenden, Hertfordshire, founded by John Bennet Lawes.",
            ),
            "John Bennet Lawes began field experiments on his family estate to test fertilisers, and some of them are still running today. Ronald Fisher's work here on analysing crop trials laid foundations for modern statistics.",
        ),
        ScienceMystery(
            "neutron", MysteryCategory.DISCOVERY, "Neutron",
            listOf(
                "Radiation from beryllium hit by alpha particles puzzled scientists before I was identified.",
                "James Chadwick discovered me in 1932 at the Cavendish Laboratory in Cambridge.",
                "My discoverer won the 1935 Nobel Prize in Physics.",
                "I have almost the same mass as a proton but carry no electric charge.",
                "I am the neutral particle that sits alongside protons in the nucleus.",
            ),
            "Beryllium bombarded with alpha particles gave off a mysterious penetrating radiation that others mistook for gamma rays. In 1932 James Chadwick showed it was made of uncharged particles about as heavy as protons, which he called neutrons.",
        ),
        ScienceMystery(
            "galvanometer", MysteryCategory.INSTRUMENT, "Galvanometer",
            listOf(
                "Hans Christian Oersted's 1820 discovery that a current deflects a compass needle made me possible.",
                "I am named after Luigi Galvani, who studied twitching frogs' legs.",
                "In my moving-coil version, a coil turns between the poles of a magnet.",
                "My needle can swing either way from a central zero.",
                "I detect small electric currents and show which way they flow.",
            ),
            "Johann Schweigger built one of the first in 1820 by wrapping wire around a compass. Later designs became so sensitive that they were used to detect signals on transatlantic telegraph cables.",
        ),
        ScienceMystery(
            "glenn_seaborg", MysteryCategory.SCIENTIST, "Glenn Seaborg",
            listOf(
                "I was born in Ishpeming, Michigan, to a family of Swedish descent.",
                "During the Manhattan Project I developed ways to separate plutonium in Chicago.",
                "I proposed the actinide series, which changed the shape of the periodic table.",
                "I co-discovered plutonium, americium and several other elements, sharing the 1951 Nobel Prize in Chemistry.",
                "Element 106 was named after me while I was still alive.",
            ),
            "Glenn Seaborg was an American chemist who helped discover ten elements heavier than uranium. His actinide concept reorganised the periodic table, and he later chaired the US Atomic Energy Commission.",
        ),
        ScienceMystery(
            "copper", MysteryCategory.ELEMENT, "Copper",
            listOf(
                "I am one of very few metals that is naturally coloured rather than silvery grey.",
                "The green coat of the Statue of Liberty is a patina that formed on me.",
                "My atomic number is 29.",
                "Mixing me with tin makes bronze.",
                "I am the reddish brown metal inside most household electrical wires.",
            ),
            "Humans have used this metal for around 10000 years, and its name comes from the Latin for metal of Cyprus. It conducts electricity so well that it carries current through almost every building and device.",
        ),
        ScienceMystery(
            "curie_institute", MysteryCategory.PLACE, "Curie Institute",
            listOf(
                "Marguerite Perey discovered francium here in 1939.",
                "Artificial radioactivity was discovered here in 1934 by a husband and wife team.",
                "I grew out of a Paris radium laboratory completed in 1914.",
                "Today I am a leading cancer research and treatment centre in Paris.",
                "I am named after the double Nobel laureate who discovered polonium and radium.",
            ),
            "This Paris centre grew from the radium laboratory where Marie Curie led research into radioactivity. Her daughter Irene and son-in-law Frederic discovered artificial radioactivity here, and it is now a major cancer centre.",
        ),
        ScienceMystery(
            "carbon_dioxide", MysteryCategory.DISCOVERY, "Carbon Dioxide",
            listOf(
                "Joseph Black described me in the 1750s and called me fixed air.",
                "Black found me released when he heated magnesia alba and limestone.",
                "Joseph Priestley dissolved me in water to make artificial fizzy water in 1767.",
                "I turn limewater milky.",
                "Plants take me in for photosynthesis, and burning fossil fuels adds me to the air.",
            ),
            "In the 1750s Joseph Black showed that heating limestone released a gas that was different from ordinary air and could be fixed back into solids. He called it fixed air, and it is now known as carbon dioxide.",
        ),
        ScienceMystery(
            "leyden_jar", MysteryCategory.INSTRUMENT, "Leyden Jar",
            listOf(
                "I was invented independently by Ewald Georg von Kleist in 1745 and Pieter van Musschenbroek in 1746.",
                "I have metal foil on my inside and outside surfaces, separated by glass.",
                "Benjamin Franklin linked several of me together and called the result a battery.",
                "I am an early form of capacitor that stores static electricity.",
                "I am named after the Dutch university city where I was developed.",
            ),
            "Musschenbroek gave himself such a painful shock from one that he wrote he would not repeat it for the whole kingdom of France. It was the first device that could store a large electric charge and release it all at once.",
        ),
        ScienceMystery(
            "robert_bunsen", MysteryCategory.SCIENTIST, "Robert Bunsen",
            listOf(
                "I lost the sight of one eye in an explosion while studying arsenic compounds.",
                "I found that iron oxide hydrate can be used as an antidote to arsenic poisoning.",
                "I spent most of my career as a professor at the University of Heidelberg.",
                "With Gustav Kirchhoff I used spectroscopy to discover caesium and rubidium.",
                "A gas burner found in school laboratories is named after me.",
            ),
            "Robert Bunsen was a German chemist who, with Gustav Kirchhoff, showed that every element gives off its own pattern of coloured light. Their spectroscope became a powerful tool for discovering elements and studying the stars.",
        ),
        ScienceMystery(
            "silver", MysteryCategory.ELEMENT, "Silver",
            listOf(
                "I conduct electricity better than any other element.",
                "Argentina takes its name from the Latin word for me.",
                "My atomic number is 47.",
                "Old photographic film relied on light sensitive compounds of mine.",
                "I tarnish black over time, and athletes who finish second at the Olympics receive a medal of me.",
            ),
            "This precious metal has been used for coins and jewellery for thousands of years. Its chemical symbol, Ag, comes from argentum, the Latin name for it.",
        ),
        ScienceMystery(
            "ashmolean_museum", MysteryCategory.PLACE, "Ashmolean Museum",
            listOf(
                "My original building had a chemical laboratory in its basement where lectures were given.",
                "My first collection came largely from John Tradescant and his son, gardeners to royalty.",
                "I hold the Alfred Jewel and the Messiah violin by Stradivari.",
                "I opened in 1683, making me one of the world's first public collections.",
                "I am Oxford University's great collection of art and archaeology, named after Elias Ashmole.",
            ),
            "Elias Ashmole gave his collection of curiosities to Oxford University, and it opened to the public in 1683. Its first building also housed a chemistry laboratory, making it an early home of experimental science in Oxford.",
        ),
        ScienceMystery(
            "ozone", MysteryCategory.DISCOVERY, "Ozone",
            listOf(
                "Christian Friedrich Schönbein named me in 1840 after noticing a smell during the electrolysis of water.",
                "My name comes from the Greek word meaning to smell.",
                "I am made of three oxygen atoms joined together.",
                "CFCs were found to destroy me, which led to the Montreal Protocol in 1987.",
                "A layer of me high in the stratosphere absorbs harmful ultraviolet light from the Sun.",
            ),
            "Christian Friedrich Schönbein noticed a sharp smell during the electrolysis of water and in 1840 named the gas ozone. It was later shown to be a form of oxygen with three atoms, and its protective layer in the stratosphere became a global concern in the 1980s.",
        ),
        ScienceMystery(
            "voltaic_pile", MysteryCategory.INSTRUMENT, "Voltaic Pile",
            listOf(
                "I was announced in a letter to the Royal Society in 1800.",
                "I am a stack of zinc and copper discs separated by brine-soaked cloth or card.",
                "I was built to challenge Luigi Galvani's ideas about animal electricity.",
                "My Italian inventor's surname gave us the unit of potential difference.",
                "I was the first electrical battery to give a steady current.",
            ),
            "Within weeks of its announcement, William Nicholson and Anthony Carlisle used one to split water into hydrogen and oxygen. Humphry Davy later used huge ones to isolate sodium and potassium for the first time.",
        ),
        ScienceMystery(
            "william_ramsay", MysteryCategory.SCIENTIST, "William Ramsay",
            listOf(
                "I was born in Glasgow and later worked at University College London.",
                "In 1894 Lord Rayleigh and I discovered argon in the air.",
                "In 1895 I found helium on Earth, released from a uranium mineral.",
                "With Morris Travers I discovered neon, krypton and xenon in 1898.",
                "I won the 1904 Nobel Prize in Chemistry for discovering the noble gases, a whole new group of the periodic table.",
            ),
            "William Ramsay was a Scottish chemist who discovered most of the noble gases. His work added an entirely new column to the periodic table.",
        ),
        ScienceMystery(
            "tin", MysteryCategory.ELEMENT, "Tin",
            listOf(
                "When a bar of me is bent, it makes a faint crackling sound known as my cry.",
                "In long spells of cold, I can slowly crumble into a grey powder, a change called my pest.",
                "My atomic number is 50.",
                "Mixing copper with me makes bronze.",
                "Food cans are steel coated with a thin protective layer of me.",
            ),
            "Adding this soft metal to copper launched the Bronze Age thousands of years ago. Its symbol, Sn, comes from stannum, its Latin name.",
        ),
        ScienceMystery(
            "lowell_observatory", MysteryCategory.PLACE, "Lowell Observatory",
            listOf(
                "Vesto Slipher measured large redshifts of spiral nebulae here, early evidence of an expanding universe.",
                "My founder built me partly to study what he believed were canals on Mars.",
                "I was founded in 1894 on Mars Hill in Flagstaff, Arizona.",
                "Clyde Tombaugh discovered Pluto here in 1930.",
                "I am named after Percival, a wealthy Boston businessman turned astronomer.",
            ),
            "A wealthy Bostonian founded this Arizona observatory to search for signs of life on Mars. Its astronomers instead made lasting discoveries, including the redshifts of distant galaxies and the dwarf planet Pluto.",
        ),
        ScienceMystery(
            "kevlar", MysteryCategory.DISCOVERY, "Kevlar",
            listOf(
                "I began in 1965 as an unusually cloudy, runny polymer solution.",
                "Stephanie Kwolek invented me at DuPont.",
                "I am a para-aramid fibre whose molecules line up in rigid chains.",
                "Weight for weight I am about five times stronger than steel.",
                "I am the fibre used to make bulletproof vests.",
            ),
            "In 1965 Stephanie Kwolek made a cloudy polymer solution that colleagues expected to be useless, but she insisted it be spun into fibre. The result was astonishingly strong and stiff, and Kevlar went on sale in the early 1970s.",
        ),
        ScienceMystery(
            "kipps_apparatus", MysteryCategory.INSTRUMENT, "Kipps Apparatus",
            listOf(
                "I am made of three glass bulbs stacked on top of each other.",
                "When you close my tap, trapped pressure pushes the acid away from the solid and the reaction stops.",
                "I was once used to make hydrogen sulfide for qualitative analysis.",
                "I produce a steady supply of hydrogen or carbon dioxide whenever you open my tap.",
                "A Dutch pharmacist called Petrus Jacobus Kipp designed me around 1844.",
            ),
            "Before cylinders of compressed gas were common, chemists relied on it to make hydrogen sulfide, hydrogen and carbon dioxide on demand. Its self-regulating design meant the reaction stopped automatically when the tap was closed.",
        ),
        ScienceMystery(
            "asima_chatterjee", MysteryCategory.SCIENTIST, "Asima Chatterjee",
            listOf(
                "I was born in Calcutta in 1917.",
                "In 1944 I became the first woman to earn a Doctor of Science degree from an Indian university.",
                "I studied vinca alkaloids and other natural compounds from plants.",
                "In 1975 I became the first woman to serve as general president of the Indian Science Congress.",
                "I was an Indian organic chemist who developed anti-epileptic and anti-malarial drugs from medicinal plants.",
            ),
            "Asima Chatterjee was an Indian organic chemist who studied the chemistry of medicinal plants. She developed useful drugs and opened the way for women in Indian science.",
        ),
        ScienceMystery(
            "iodine", MysteryCategory.ELEMENT, "Iodine",
            listOf(
                "When heated, my dark purple black crystals turn straight into violet vapour without melting.",
                "Your thyroid gland needs me to make its hormones.",
                "My atomic number is 53.",
                "I am added to table salt to prevent goitre.",
                "A brown solution of me turns starch blue black in a classic school test.",
            ),
            "Bernard Courtois discovered this element in 1811 while extracting chemicals from seaweed ash for gunpowder. Its name comes from the Greek word for violet, after the colour of its vapour.",
        ),
        ScienceMystery(
            "kew_gardens", MysteryCategory.PLACE, "Kew Gardens",
            listOf(
                "Rubber seeds from Brazil were germinated here in 1876 before being sent to plantations in Asia.",
                "Joseph Hooker, a close friend of Charles Darwin, was one of my directors.",
                "My Victorian Palm House is a landmark glass and iron greenhouse.",
                "I became a UNESCO World Heritage Site in 2003.",
                "I am the Royal Botanic site beside the Thames in south-west London.",
            ),
            "These botanic gardens hold one of the largest collections of living plants in the world, along with a huge herbarium. Botanists here have long studied, named and conserved plants from every continent.",
        ),
        ScienceMystery(
            "photosynthesis", MysteryCategory.DISCOVERY, "Photosynthesis",
            listOf(
                "I was hinted at in 1771 when Joseph Priestley found a sprig of mint could restore air in which a candle had gone out.",
                "Jan Ingenhousz showed in 1779 that I only happen when plants are in light.",
                "Melvin Calvin won the 1961 Nobel Prize in Chemistry for mapping part of my chemistry.",
                "I turn carbon dioxide and water into glucose and oxygen.",
                "Green plants use me, with chlorophyll and sunlight, to make their own food.",
            ),
            "In 1771 Joseph Priestley found that a mint plant could restore air spoiled by a burning candle. In 1779 Jan Ingenhousz showed that plants only do this in light, a key step towards understanding photosynthesis.",
        ),
        ScienceMystery(
            "soxhlet_extractor", MysteryCategory.INSTRUMENT, "Soxhlet Extractor",
            listOf(
                "I was first designed to measure the fat content of milk.",
                "A siphon arm empties my middle section each time the solvent reaches a certain level.",
                "I sit between a round-bottomed flask and a condenser.",
                "I repeatedly wash a solid sample with freshly distilled hot solvent without anyone watching me.",
                "I was invented in 1879 by a German agricultural chemist named Franz, and I carry his surname.",
            ),
            "Solvent boils, condenses onto a paper thimble holding the sample, and siphons back into the flask carrying dissolved compounds with it. The cycle can run unattended for hours, so a small amount of solvent can extract a lot of material.",
        ),
        ScienceMystery(
            "prafulla_chandra_ray", MysteryCategory.SCIENTIST, "Prafulla Chandra Ray",
            listOf(
                "I earned my doctorate in science at the University of Edinburgh.",
                "In 1896 I discovered a stable compound called mercurous nitrite.",
                "I wrote a scholarly book called A History of Hindu Chemistry.",
                "I founded Bengal Chemicals and Pharmaceuticals in Calcutta.",
                "I taught at Presidency College in Calcutta and am often called the father of Indian chemistry.",
            ),
            "Prafulla Chandra Ray was an Indian chemist, teacher and entrepreneur who built up chemical research and industry in India. He trained a generation of chemists and founded one of the country's first pharmaceutical companies.",
        ),
        ScienceMystery(
            "xenon", MysteryCategory.ELEMENT, "Xenon",
            listOf(
                "In 1962 I became the first noble gas shown to form a chemical compound.",
                "Ion thrusters on some spacecraft use me as their propellant.",
                "My atomic number is 54.",
                "Bright car headlamps and camera flash tubes often contain me.",
                "I am a heavy noble gas whose name comes from the Greek word for stranger.",
            ),
            "William Ramsay and Morris Travers discovered this rare gas in 1898 in the leftovers of evaporated liquid air. Neil Bartlett's 1962 compound of it overturned the idea that noble gases could never react.",
        ),
        ScienceMystery(
            "super_kamiokande", MysteryCategory.PLACE, "Super Kamiokande",
            listOf(
                "About 11,000 light detectors called photomultiplier tubes line my walls.",
                "I hold 50,000 tonnes of ultrapure water about 1,000 metres underground.",
                "In 1998 I showed that neutrinos change flavour, which means they have mass.",
                "Takaaki Kajita shared the 2015 Nobel Prize in Physics for work done with me.",
                "I am the giant underground neutrino detector in a mine in Gifu, Japan.",
            ),
            "This detector sits deep inside a Japanese mountain to shield it from cosmic rays, and it watches for faint flashes of light made by neutrinos. Its discovery that neutrinos oscillate showed they have mass and earned a Nobel Prize.",
        ),
        ScienceMystery(
            "catalytic_converter", MysteryCategory.DISCOVERY, "Catalytic Converter",
            listOf(
                "Eugene Houdry patented an early version of me in the 1950s.",
                "I became standard on new cars in the United States from 1975.",
                "I contain a honeycomb coated with platinum, palladium and rhodium.",
                "I turn carbon monoxide, nitrogen oxides and unburnt hydrocarbons into less harmful gases.",
                "I sit in a car's exhaust system to cut pollution.",
            ),
            "Eugene Houdry, a French engineer working in the United States, patented an early device in the 1950s to clean up exhaust fumes. Catalytic converters became standard on new American cars from 1975 and on new petrol cars in the UK from 1993.",
        ),
        ScienceMystery(
            "rotary_evaporator", MysteryCategory.INSTRUMENT, "Rotary Evaporator",
            listOf(
                "I lower the pressure so that solvents boil at a lower temperature.",
                "My flask turns while partly dipped in a warm water bath.",
                "My turning spreads the liquid into a thin film with a large surface area.",
                "Organic chemists use me to remove solvent gently from a product.",
                "Researchers often call me a rotavap.",
            ),
            "Lyman Craig is credited with the modern design in 1950, and the Swiss company Büchi began selling it in 1957. Chefs have even borrowed it to capture delicate flavours from fruit and herbs.",
        ),
        ScienceMystery(
            "tu_youyou", MysteryCategory.SCIENTIST, "Tu Youyou",
            listOf(
                "I studied pharmacy in Beijing in the 1950s.",
                "In 1969 I joined a secret national research effort, Project 523, to find new malaria treatments.",
                "I found a clue in an ancient text by Ge Hong that recommended soaking sweet wormwood in cold water.",
                "I volunteered to test my plant extract on myself before it was tried on patients.",
                "In 2015 I became the first Chinese woman to win a Nobel Prize, for discovering artemisinin.",
            ),
            "Tu Youyou is a Chinese pharmaceutical chemist who discovered artemisinin, a powerful antimalarial drug. Her discovery, inspired by traditional Chinese medicine, has saved millions of lives.",
        ),
        ScienceMystery(
            "caesium", MysteryCategory.ELEMENT, "Caesium",
            listOf(
                "Bunsen and Kirchhoff discovered me in 1860 from bright blue lines in the spectrum of mineral water.",
                "A radioactive isotope of mine with mass number 137 was released by the Chernobyl disaster.",
                "My atomic number is 55.",
                "I am a soft golden metal that would melt on a warm day or in your hand.",
                "Atomic clocks based on my atoms define the length of one second.",
            ),
            "Its name comes from the Latin word for sky blue, after the colour of its spectral lines. It is one of the most reactive metals and explodes on contact with water.",
        ),
        ScienceMystery(
            "deutsches_museum", MysteryCategory.PLACE, "Deutsches Museum",
            listOf(
                "The engineer Oskar von Miller founded me in 1903.",
                "I display the first German submarine, U-1.",
                "My main building stands on an island in the River Isar.",
                "I am one of the world's largest collections of science and technology.",
                "I am Munich's huge science and technology collection, with a German name.",
            ),
            "Founded by an electrical engineer, this Munich institution was one of the first to let visitors operate working exhibits. Its galleries cover everything from mining and chemistry to aircraft and astronomy.",
        ),
        ScienceMystery(
            "paracetamol", MysteryCategory.DISCOVERY, "Paracetamol",
            listOf(
                "Harmon Northrop Morse first made me in 1878.",
                "In 1948 Bernard Brodie and Julius Axelrod showed that I am the active product of an older drug called acetanilide.",
                "I went on sale in Britain in 1956 under the brand name Panadol.",
                "In the United States I am called acetaminophen.",
                "I am a common medicine for headaches and fevers, but an overdose can damage the liver.",
            ),
            "Paracetamol was first made in 1878 but was largely ignored for decades. In 1948 Bernard Brodie and Julius Axelrod showed it was the useful product of an older drug, and it soon became one of the world's most popular painkillers.",
        ),
        ScienceMystery(
            "cloud_chamber", MysteryCategory.INSTRUMENT, "Cloud Chamber",
            listOf(
                "I earned Charles Thomson Rees Wilson a share of the 1927 Nobel Prize in Physics.",
                "Inside me, the air is supersaturated with water or alcohol vapour.",
                "Carl Anderson used one of me to discover the positron in 1932.",
                "Charged particles leave trails inside me as droplets condense on the ions they create.",
                "I let you see the tracks of radiation as thin lines of mist.",
            ),
            "Wilson was inspired by the optical effects he saw around the summit of Ben Nevis in 1894 and set out to recreate them in the lab. A simple version can be built at home with dry ice and isopropyl alcohol.",
        ),
        ScienceMystery(
            "frances_arnold", MysteryCategory.SCIENTIST, "Frances Arnold",
            listOf(
                "I studied mechanical and aerospace engineering at Princeton University.",
                "I co-founded companies that use engineered enzymes to make renewable fuels and chemicals.",
                "I am a professor at the California Institute of Technology.",
                "I breed better enzymes in the laboratory through repeated rounds of random mutation and selection.",
                "In 2018 I became the fifth woman to win the Nobel Prize in Chemistry, for the directed evolution of enzymes.",
            ),
            "Frances Arnold is an American chemical engineer who uses evolution in the laboratory to create new enzymes. Her methods are used to make medicines and greener fuels and chemicals.",
        ),
        ScienceMystery(
            "europium", MysteryCategory.ELEMENT, "Europium",
            listOf(
                "I am one of the most reactive rare earth metals, tarnishing quickly in air.",
                "My compounds provided the red glow in old colour television screens.",
                "My atomic number is 63.",
                "Banknotes of a major currency use my glowing compounds as an anti-forgery feature under ultraviolet light.",
                "I am a lanthanide named after a continent.",
            ),
            "Eugène-Anatole Demarçay identified this element in 1901 and named it after his home continent. Its compounds glow brightly under ultraviolet light, which makes them useful in lighting and security inks.",
        ),
        ScienceMystery(
            "parkes_observatory", MysteryCategory.PLACE, "Parkes Observatory",
            listOf(
                "My dish was given the Wiradjuri name Murriyang in 2020.",
                "The first fast radio burst was found in archived data from my telescope.",
                "Television pictures of the Apollo 11 moonwalk were relayed through me.",
                "A 2000 comedy film called The Dish told my story.",
                "I am a 64-metre radio telescope near a country town in New South Wales.",
            ),
            "This Australian radio telescope has worked since 1961 and helped bring the Apollo 11 moonwalk to television viewers. It has also discovered many pulsars and the first known fast radio burst.",
        ),
        ScienceMystery(
            "safety_lamp", MysteryCategory.DISCOVERY, "Safety Lamp",
            listOf(
                "George Stephenson developed a rival version of me at about the same time, nicknamed the Geordie.",
                "Humphry Davy invented me in 1815.",
                "A fine wire gauze around my flame stops it from igniting the gas outside.",
                "I protected coal miners from explosions of firedamp, which is mostly methane.",
                "I am a miner's light designed not to set off explosions underground.",
            ),
            "Explosions of firedamp were killing many coal miners, so in 1815 Humphry Davy designed a lamp whose flame was surrounded by fine wire gauze. The gauze absorbed heat and stopped the flame from igniting the gas around it.",
        ),
        ScienceMystery(
            "bubble_chamber", MysteryCategory.INSTRUMENT, "Bubble Chamber",
            listOf(
                "A giant version of me at CERN called Gargamelle found evidence for weak neutral currents in 1973.",
                "I am filled with a superheated liquid, often liquid hydrogen.",
                "Charged particles passing through me leave trails of tiny pockets of vapour.",
                "Donald Glaser won the 1960 Nobel Prize in Physics for inventing me.",
                "I am the boiling-liquid cousin of Wilson's misty particle detector.",
            ),
            "Its tracks were photographed from several angles so that physicists could rebuild particle paths in three dimensions. Electronic detectors largely replaced it from the 1980s onwards.",
        ),
        ScienceMystery(
            "harry_kroto", MysteryCategory.SCIENTIST, "Harry Kroto",
            listOf(
                "I was born in Wisbech, England, to parents who had fled Nazi Germany.",
                "I loved graphic design and set up the Vega Science Trust to make science films.",
                "I studied long chains of carbon atoms detected in interstellar space.",
                "I worked at the University of Sussex for most of my career.",
                "With Robert Curl and Richard Smalley I discovered the football-shaped molecule C60, buckminsterfullerene.",
            ),
            "Harry Kroto was an English chemist who shared the 1996 Nobel Prize in Chemistry for discovering the fullerenes. These cage-like carbon molecules opened up new areas of nanoscience.",
        ),
        ScienceMystery(
            "osmium", MysteryCategory.ELEMENT, "Osmium",
            listOf(
                "Hard alloys of mine were once used to tip fountain pen nibs and record player needles.",
                "My tetroxide is used to stain fatty tissue for electron microscopes.",
                "My atomic number is 76.",
                "My name comes from the Greek word for smell, because my oxide has a sharp odour.",
                "I am the densest naturally occurring element.",
            ),
            "Smithson Tennant discovered this platinum group metal in 1803 in the residue left after dissolving platinum ore. It narrowly beats iridium as the densest element, though the two are so close that their order was debated for years.",
        ),
        ScienceMystery(
            "cold_spring_harbor", MysteryCategory.PLACE, "Cold Spring Harbor",
            listOf(
                "I host famous annual symposia on quantitative biology.",
                "Hershey and Chase showed here with their blender experiment that DNA is the genetic material.",
                "Barbara McClintock discovered jumping genes in maize while working here.",
                "James Watson led me for decades after co-discovering the DNA double helix.",
                "I am a biology laboratory on the north shore of Long Island, named after a chilly inlet.",
            ),
            "This laboratory on Long Island has been a centre of genetics for over a century. Key experiments on DNA and jumping genes were carried out here, and it now studies cancer and neuroscience.",
        ),
        ScienceMystery(
            "pasteurisation", MysteryCategory.DISCOVERY, "Pasteurisation",
            listOf(
                "I was first used in the 1860s to stop wine from going sour.",
                "My inventor also developed vaccines against rabies and anthrax.",
                "I kill most harmful microbes by gentle heating, without boiling.",
                "Milk is commonly treated with me by heating it to 72 degrees Celsius for 15 seconds.",
                "I am a heat treatment named after a famous French microbiologist, and most milk you buy has had me.",
            ),
            "Louis Pasteur showed in the 1860s that microbes made wine and beer spoil, and that gentle heating could kill them without ruining the drink. The method was later applied to milk and has prevented countless cases of disease.",
        ),
        ScienceMystery(
            "large_hadron_collider", MysteryCategory.INSTRUMENT, "Large Hadron Collider",
            listOf(
                "My ring is about 27 kilometres around.",
                "I lie underground beneath the border between France and Switzerland.",
                "I first sent beams around my ring in 2008.",
                "I helped scientists discover the Higgs boson in 2012.",
                "I am the giant particle accelerator at CERN that smashes protons together.",
            ),
            "Its superconducting magnets are cooled to about 1.9 kelvin, colder than outer space. The ATLAS and CMS experiments announced the discovery of the Higgs boson on 4 July 2012.",
        ),
        ScienceMystery(
            "ahmed_zewail", MysteryCategory.SCIENTIST, "Ahmed Zewail",
            listOf(
                "I was born in Egypt and studied at Alexandria University.",
                "I earned my PhD at the University of Pennsylvania and became a professor at Caltech.",
                "I used extremely short laser flashes to watch chemical bonds breaking and forming.",
                "I am often called the father of femtochemistry.",
                "In 1999 I became the first Egyptian to win a Nobel Prize in a science.",
            ),
            "Ahmed Zewail was an Egyptian American chemist who used ultrafast lasers to film chemical reactions as they happen. His work on femtochemistry earned him the 1999 Nobel Prize in Chemistry.",
        ),
        ScienceMystery(
            "gold", MysteryCategory.ELEMENT, "Gold",
            listOf(
                "I can be hammered into leaf so thin that light passing through it looks green.",
                "Most acids cannot touch me, but a mixture called aqua regia dissolves me.",
                "My atomic number is 79.",
                "My chemical symbol comes from aurum, my Latin name.",
                "I am the yellow precious metal of crowns, coins and wedding rings.",
            ),
            "Because it does not tarnish, this metal has been treasured for jewellery and money for thousands of years. Much of it on Earth is thought to have formed in violent cosmic events such as colliding neutron stars.",
        ),
        ScienceMystery(
            "stagg_field", MysteryCategory.PLACE, "Stagg Field",
            listOf(
                "Henry Moore's sculpture Nuclear Energy now marks the spot where my stands once were.",
                "My old site is now occupied by the Regenstein Library.",
                "Enrico Fermi's team built Chicago Pile-1 in a squash court beneath my stands.",
                "On 2 December 1942 the first self-sustaining nuclear chain reaction took place under my west stands.",
                "I was the University of Chicago's old football stadium, named after its long-serving coach.",
            ),
            "Under the stands of this university sports ground, Enrico Fermi's team stacked graphite and uranium to build the first nuclear reactor. On 2 December 1942 it achieved the first controlled, self-sustaining chain reaction.",
        ),
        ScienceMystery(
            "chromatography", MysteryCategory.DISCOVERY, "Chromatography",
            listOf(
                "Archer Martin and Richard Synge won the 1952 Nobel Prize in Chemistry for developing a form of me.",
                "Mikhail Tsvet invented me in the early 1900s to separate plant pigments.",
                "My name comes from Greek words meaning colour writing.",
                "I separate mixtures because different substances travel at different speeds through a stationary phase.",
                "At school you test inks with me by letting water creep up a strip of filter paper.",
            ),
            "In the early 1900s the botanist Mikhail Tsvet poured plant extracts through a column of powder and saw the pigments separate into coloured bands. His method, chromatography, became one of the most widely used techniques in chemistry.",
        ),
        ScienceMystery(
            "dewar_flask", MysteryCategory.INSTRUMENT, "Dewar Flask",
            listOf(
                "A vacuum between my two walls stops heat moving by conduction and convection.",
                "My inner surfaces are silvered to reflect heat radiation.",
                "Scientists store liquid nitrogen in me.",
                "A household version of me keeps soup hot or drinks cold for hours.",
                "I was invented in 1892 by the Scottish scientist who first liquefied hydrogen, and I carry his surname.",
            ),
            "James Dewar designed it in 1892 to store liquefied gases and never patented it. A German company called Thermos later turned it into a popular household product.",
        ),
        ScienceMystery(
            "mario_molina", MysteryCategory.SCIENTIST, "Mario Molina",
            listOf(
                "As a child I turned a bathroom in my family home into a chemistry laboratory.",
                "I was born in Mexico City.",
                "I worked with F. Sherwood Rowland at the University of California, Irvine.",
                "In 1974 Rowland and I warned that chlorofluorocarbons, or CFCs, could destroy the ozone layer.",
                "I was the first person born in Mexico to win a Nobel Prize in Chemistry, sharing it in 1995.",
            ),
            "Mario Molina was a Mexican chemist who discovered how CFCs released by people damage the ozone layer. His research led to the Montreal Protocol, which phased out ozone-destroying chemicals.",
        ),
        ScienceMystery(
            "bismuth", MysteryCategory.ELEMENT, "Bismuth",
            listOf(
                "My only natural isotope is radioactive, but its half-life is over a billion times the age of the universe.",
                "Like water, I expand when I freeze.",
                "My atomic number is 83.",
                "A compound of mine is the active ingredient in some pink stomach remedies.",
                "I grow staircase shaped crystals that shimmer with rainbow colours.",
            ),
            "For a long time this heavy metal was thought to be completely stable, until scientists detected its extremely slow alpha decay in 2003. Unlike its neighbours lead and polonium, it has very low toxicity.",
        ),
        ScienceMystery(
            "riken", MysteryCategory.PLACE, "Riken",
            listOf(
                "I was founded in 1917 with support from the industrialist Eiichi Shibusawa.",
                "The supercomputer Fugaku was built for my centre in Kobe.",
                "My main campus is in Wako, Saitama Prefecture.",
                "Kosuke Morita's team here made element 113.",
                "I am the Japanese research organisation credited with discovering nihonium.",
            ),
            "This is Japan's largest research organisation, working on everything from physics to biology. In 2016 its discovery of element 113 was recognised, and the element was named nihonium after Japan.",
        ),
        ScienceMystery(
            "haemoglobin", MysteryCategory.DISCOVERY, "Haemoglobin",
            listOf(
                "Max Perutz shared the 1962 Nobel Prize in Chemistry for working out my structure by X-ray crystallography.",
                "Linus Pauling showed in 1949 that sickle cell anaemia is linked to an abnormal form of me.",
                "I am made of four protein chains, each holding an iron atom.",
                "Carbon monoxide is dangerous because it binds to me much more tightly than oxygen.",
                "I am the red protein in your blood that carries oxygen.",
            ),
            "Max Perutz spent more than twenty years using X-ray crystallography to work out the shape of haemoglobin, publishing his first model in 1959. His work showed how this protein picks up oxygen in the lungs and releases it in the body.",
        ),
        ScienceMystery(
            "gold_leaf_electroscope", MysteryCategory.INSTRUMENT, "Gold Leaf Electroscope",
            listOf(
                "Abraham Bennet described me in 1787.",
                "I have a metal cap on top of a rod, with a very thin metal strip hanging inside a glass case.",
                "When I am charged, my thin strip is repelled by the rod and rises.",
                "Radiation makes me lose my charge, because it ionises the air around my strip.",
                "I detect static charge using a strip of precious metal beaten so thin that light shines through it.",
            ),
            "Abraham Bennet used metal so thin that it responds to tiny charges. Early researchers of radioactivity used these instruments, because radiation ionises the air and makes a charged one slowly discharge.",
        ),
        ScienceMystery(
            "joseph_black", MysteryCategory.SCIENTIST, "Joseph Black",
            listOf(
                "I was born in Bordeaux, where my father worked in the wine trade.",
                "I taught medicine and chemistry at the universities of Glasgow and Edinburgh.",
                "I was a friend and mentor to the steam engine pioneer James Watt.",
                "I developed the idea of latent heat, the heat absorbed or released when a substance changes state.",
                "In the 1750s I discovered carbon dioxide, which I called fixed air.",
            ),
            "Joseph Black was a Scottish chemist and physician who discovered carbon dioxide. His work on latent heat and specific heat helped lay the foundations of thermodynamics.",
        ),
        ScienceMystery(
            "uranium", MysteryCategory.ELEMENT, "Uranium",
            listOf(
                "Henri Becquerel discovered radioactivity in 1896 using salts of mine.",
                "Yellowcake is a concentrated powder of my oxides.",
                "My atomic number is 92.",
                "My isotope with mass number 235 can sustain a nuclear chain reaction.",
                "I fuel most nuclear power stations and am named after the seventh planet.",
            ),
            "Martin Heinrich Klaproth discovered this element in 1789 and named it after a planet found only eight years earlier. For over a century its compounds were used to colour glass and ceramics a glowing yellow green.",
        ),
        ScienceMystery(
            "dubna", MysteryCategory.PLACE, "Dubna",
            listOf(
                "My Joint Institute for Nuclear Research was founded in 1956.",
                "Element 118 is named after Yuri Oganessian, who has led superheavy element research here.",
                "Flerovium and moscovium were first made in my laboratories with American partners.",
                "I am a science town on the Volga river north of Moscow.",
                "Element 105 is named after me.",
            ),
            "This Russian science town is home to an international nuclear research centre where many superheavy elements were first made. Element 105, dubnium, is named after the town.",
        ),
        ScienceMystery(
            "electrolysis", MysteryCategory.DISCOVERY, "Electrolysis",
            listOf(
                "In 1800 William Nicholson and Anthony Carlisle used me to split water.",
                "Humphry Davy used me to isolate sodium and potassium.",
                "I need two electrodes and a liquid that conducts.",
                "Michael Faraday worked out the laws that describe me.",
                "I use electricity to break compounds apart.",
            ),
            "Electrolysis drives chemical reactions with an electric current. It is used to extract aluminium, purify copper, electroplate metals and make hydrogen.",
        ),
        ScienceMystery(
            "polarimeter", MysteryCategory.INSTRUMENT, "Polarimeter",
            listOf(
                "Jean-Baptiste Biot discovered in 1815 that some liquids rotate polarised light, the effect I measure.",
                "I have two polarising filters with a sample tube between them.",
                "I tell you whether a substance is dextrorotatory or laevorotatory.",
                "Sugar refiners use me to work out the concentration of sugar solutions.",
                "I measure the angle through which a chiral substance turns plane-polarised light.",
            ),
            "Louis Pasteur used optical rotation in 1848 to show that tartaric acid crystals come in mirror-image forms. The angle of rotation depends on the concentration, the path length, the temperature and the wavelength of light.",
        ),
    )

    const val PER_DAY = 3
    /** Five chances keeps the daily run welcoming without changing the maximum leaderboard score. */
    const val STARTING_LIVES = 5
    /** Solving without a single wrong letter. */
    const val PERFECT_BONUS = 25
    /** Five remaining lives award the same maximum 150 points as the previous three-life rules. */
    const val LIFE_BONUS = 30

    /** Every mystery, including the process and phenomenon mysteries used from the launch date. */
    val expanded: List<ScienceMystery> by lazy { all + MoreMysteries.processes + MoreMysteries.phenomena }

    /**
     * The categories of a slot taken in turn (element, instrument, place, element…), so one slot
     * never shows the same kind of mystery two days running.
     */
    private val pools: Map<MysterySlot, List<ScienceMystery>> by lazy {
        MysterySlot.entries.associateWith { slot ->
            val lists = slot.categories.map { category -> expanded.filter { it.category == category } }
            List(lists.maxOf { it.size }) { round -> lists.mapNotNull { it.getOrNull(round) } }.flatten()
        }
    }

    /** Days with slot roles start with themed boards; earlier days replay exactly as before. */
    fun usesSlots(date: LocalDate): Boolean = !date.isBefore(DailyPlans.LAUNCH_DATE)

    /**
     * Today's three mysteries. Before launch, consecutive days take the next three of the classic
     * catalogue. From launch, each slot cycles through its own pool. Adding mysteries to a pool
     * changes which one past dates show, so add them with a new launch date if old friend
     * challenges must replay exactly.
     */
    fun forDay(date: LocalDate = LocalDate.now(ZoneOffset.UTC)): List<ScienceMystery> {
        if (!usesSlots(date)) return classicForDay(date)
        // Connection Friday: three linked mysteries, one per slot.
        Connections.forDate(date)?.let { return it.mysteries }
        val day = date.toEpochDay() - DailyPlans.LAUNCH_DATE.toEpochDay()
        return MysterySlot.entries.map { slot ->
            val pool = pools.getValue(slot)
            pool[Math.floorMod(day, pool.size.toLong()).toInt()]
        }
    }

    fun classicForDay(date: LocalDate): List<ScienceMystery> {
        val start = Math.floorMod(date.toEpochDay() * PER_DAY, all.size.toLong()).toInt()
        return List(PER_DAY) { all[(start + it) % all.size] }
    }

    /** The role of the mystery at [offset] on [date], or null on days before slot roles. */
    fun slotFor(date: LocalDate, offset: Int): MysterySlot? =
        if (usesSlots(date)) MysterySlot.entries.getOrNull(offset) else null

    /** Days before any slot repeats a mystery. */
    val daysOfContent: Int get() = pools.values.minOf { it.size }

    fun today(date: LocalDate = LocalDate.now(ZoneOffset.UTC)): ScienceMystery = forDay(date).first()
}
