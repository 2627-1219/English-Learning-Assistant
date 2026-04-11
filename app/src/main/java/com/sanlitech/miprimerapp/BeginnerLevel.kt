package com.sanlitech.miprimerapp

// ══════════════════════════════════════════════════════════════════════════════
//  BEGINNER LEVEL  —  Para niños de primer grado y principiantes absolutos
//
//  Basado en:
//    · Cambridge Young Learners English (Pre-A1 Starters) — Cambridge Assessment
//    · Oxford Phonics World & Oxford Read and Discover (OUP)
//    · Pearson English Young Learners curriculum
//    · British Council LearnEnglish Kids syllabus
//
//  DINÁMICA: ENSEÑAR → PRACTICAR → PREGUNTAR
//    1. TEACH  → La app muestra la palabra/frase con su traducción y emoji
//    2. LISTEN → El niño escucha cómo suena en inglés
//    3. ASK    → La app pregunta y el niño repite / responde en voz alta
//
//  NOTA SOBRE RESPUESTAS ABIERTAS:
//    Las frases que piden datos personales (nombre, edad, color favorito, etc.)
//    usan como modelAnswer solo la ESTRUCTURA de la frase sin el dato variable.
//    Así SpeechUtils.similarity() compara la estructura y no el valor personal.
//
//  SpokenPhrase(prompt, answer, translation, level)
//  ~350 frases  ·  Nivel: BEGINNER (pre-A1)
// ══════════════════════════════════════════════════════════════════════════════

val BEGINNER_PHRASES = listOf(

    // ════════════════════════════════════════════════════════════════════════
    //  BLOQUE 1 — SALUDOS 👋
    // ════════════════════════════════════════════════════════════════════════

    SpokenPhrase(
        "👋 APRENDE: En inglés, 'Hola' se dice → HELLO o HI. ¡Repítelo!",
        "Hello! Hi!",
        "¡Hola!",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 PRACTICA: Saluda a tu maestra en inglés. ¿Cómo le dices 'Hola'?",
        "Hello! Hi!",
        "¡Hola!",
        "Beginner"
    ),
    SpokenPhrase(
        "🌅 APRENDE: 'Buenos días' en inglés es → GOOD MORNING. ¡Repítelo!",
        "Good morning!",
        "¡Buenos días!",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 Es la mañana y ves a tu papá. ¿Qué le dices en inglés?",
        "Good morning!",
        "¡Buenos días!",
        "Beginner"
    ),
    SpokenPhrase(
        "🌇 APRENDE: 'Buenas tardes' en inglés es → GOOD AFTERNOON. ¡Repítelo!",
        "Good afternoon!",
        "¡Buenas tardes!",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 Son las 3 de la tarde y llegas a clase. ¿Cómo saludas?",
        "Good afternoon!",
        "¡Buenas tardes!",
        "Beginner"
    ),
    SpokenPhrase(
        "🌙 APRENDE: 'Buenas noches' en inglés es → GOOD NIGHT. ¡Repítelo!",
        "Good night!",
        "¡Buenas noches!",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 Es hora de dormir. ¿Qué le dices a tu mamá en inglés?",
        "Good night!",
        "¡Buenas noches!",
        "Beginner"
    ),
    SpokenPhrase(
        "👋 APRENDE: 'Adiós' en inglés es → GOODBYE o BYE BYE. ¡Repítelo!",
        "Goodbye! Bye bye!",
        "¡Adiós!",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 Tu amigo se va a casa. ¿Qué le dices en inglés?",
        "Goodbye! Bye bye!",
        "¡Adiós!",
        "Beginner"
    ),

    // ════════════════════════════════════════════════════════════════════════
    //  BLOQUE 2 — CORTESÍA 🙏
    // ════════════════════════════════════════════════════════════════════════

    SpokenPhrase(
        "🙏 APRENDE: 'Gracias' en inglés es → THANK YOU o THANKS. ¡Repítelo!",
        "Thank you! Thanks!",
        "¡Gracias!",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 Tu maestra te da un dulce. ¿Qué le dices en inglés?",
        "Thank you!",
        "¡Gracias!",
        "Beginner"
    ),
    SpokenPhrase(
        "✋ APRENDE: 'Por favor' en inglés es → PLEASE. ¡Repítelo!",
        "Please.",
        "Por favor.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 Quieres agua. ¿Cómo la pides con educación en inglés?",
        "Water, please.",
        "Agua, por favor.",
        "Beginner"
    ),
    SpokenPhrase(
        "😔 APRENDE: 'Lo siento / Perdón' en inglés es → SORRY. ¡Repítelo!",
        "Sorry! I am sorry.",
        "¡Lo siento! Perdón.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 Empujaste a tu amigo sin querer. ¿Qué le dices en inglés?",
        "Sorry! I am sorry.",
        "¡Lo siento!",
        "Beginner"
    ),
    SpokenPhrase(
        "👍 APRENDE: 'De nada' en inglés es → YOU'RE WELCOME. ¡Repítelo!",
        "You're welcome!",
        "De nada.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 Tu amigo te dice 'Thank you'. ¿Qué le respondes?",
        "You're welcome!",
        "¡De nada!",
        "Beginner"
    ),

    // ════════════════════════════════════════════════════════════════════════
    //  BLOQUE 3 — PRESENTACIONES 🙋
    // ════════════════════════════════════════════════════════════════════════

    SpokenPhrase(
        "🙋 APRENDE: Para decir tu nombre, di → MY NAME IS + tu nombre. ¡Repítelo!",
        "My name is",
        "Me llamo ___.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 Llegas a una clase nueva. Preséntate en inglés. Di: 'My name is' y agrega tu nombre.",
        "My name is",
        "Me llamo ___.",
        "Beginner"
    ),
    SpokenPhrase(
        "🔢 APRENDE: Para decir tu edad, di → I AM + número + YEARS OLD. Ejemplo: I AM SEVEN YEARS OLD.",
        "I am years old",
        "Tengo ___ años.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 ¿Cuántos años tienes? Di 'I am' + tu edad + 'years old'.",
        "I am years old",
        "Tengo ___ años.",
        "Beginner"
    ),
    SpokenPhrase(
        "❓ APRENDE: Para preguntar el nombre, di → WHAT IS YOUR NAME?",
        "What is your name?",
        "¿Cómo te llamas?",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 Hay un niño nuevo en clase. ¿Cómo le preguntas su nombre?",
        "What is your name?",
        "¿Cómo te llamas?",
        "Beginner"
    ),
    SpokenPhrase(
        "🧒 APRENDE: 'Soy un estudiante' en inglés es → I AM A STUDENT.",
        "I am a student.",
        "Soy un/una estudiante.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 Tu mamá te pregunta qué eres en la escuela. ¿Qué dices en inglés?",
        "I am a student.",
        "Soy un/una estudiante.",
        "Beginner"
    ),
    SpokenPhrase(
        "🌍 APRENDE: Para decir de dónde eres → I AM FROM + tu país. Ejemplo: I AM FROM COLOMBIA.",
        "I am from",
        "Soy de ___.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 ¿De dónde eres? Di 'I am from' y el nombre de tu país.",
        "I am from",
        "Soy de ___.",
        "Beginner"
    ),
    SpokenPhrase(
        "❓ APRENDE: Para preguntar de dónde es alguien → WHERE ARE YOU FROM?",
        "Where are you from?",
        "¿De dónde eres?",
        "Beginner"
    ),
    SpokenPhrase(
        "😊 APRENDE: Una forma de saludar y preguntar cómo está alguien → HOW ARE YOU?",
        "How are you?",
        "¿Cómo estás?",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 Tu amigo te pregunta 'How are you?' Responde que estás bien.",
        "I am fine, thank you!",
        "Estoy bien, ¡gracias!",
        "Beginner"
    ),

    // ════════════════════════════════════════════════════════════════════════
    //  BLOQUE 4 — NÚMEROS 🔢
    // ════════════════════════════════════════════════════════════════════════

    SpokenPhrase(
        "🔢 APRENDE: Cuenta del 1 al 5 → ONE, TWO, THREE, FOUR, FIVE.",
        "One, two, three, four, five.",
        "Uno, dos, tres, cuatro, cinco.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 Cuenta tus dedos de una mano en inglés.",
        "One, two, three, four, five.",
        "Uno, dos, tres, cuatro, cinco.",
        "Beginner"
    ),
    SpokenPhrase(
        "🔢 APRENDE: Del 6 al 10 → SIX, SEVEN, EIGHT, NINE, TEN.",
        "Six, seven, eight, nine, ten.",
        "Seis, siete, ocho, nueve, diez.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 ¿Cuántos dedos hay en dos manos? Cuenta del 6 al 10.",
        "Six, seven, eight, nine, ten.",
        "Seis, siete, ocho, nueve, diez.",
        "Beginner"
    ),
    SpokenPhrase(
        "🔢 APRENDE: Del 11 al 15 → ELEVEN, TWELVE, THIRTEEN, FOURTEEN, FIFTEEN.",
        "Eleven, twelve, thirteen, fourteen, fifteen.",
        "Once, doce, trece, catorce, quince.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 Di del 11 al 15 en inglés.",
        "Eleven, twelve, thirteen, fourteen, fifteen.",
        "Once, doce, trece, catorce, quince.",
        "Beginner"
    ),
    SpokenPhrase(
        "🔢 APRENDE: Del 16 al 20 → SIXTEEN, SEVENTEEN, EIGHTEEN, NINETEEN, TWENTY.",
        "Sixteen, seventeen, eighteen, nineteen, twenty.",
        "Dieciséis al veinte.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 Di los últimos cinco números hasta el veinte en inglés.",
        "Sixteen, seventeen, eighteen, nineteen, twenty.",
        "Dieciséis al veinte.",
        "Beginner"
    ),
    SpokenPhrase(
        "🔢 APRENDE: 100 en inglés es → ONE HUNDRED. 1000 es → ONE THOUSAND.",
        "One hundred. One thousand.",
        "Cien. Mil.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 ¿Cómo se dice 100 en inglés?",
        "One hundred.",
        "Cien.",
        "Beginner"
    ),
    SpokenPhrase(
        "🔢 APRENDE: Las decenas → TWENTY, THIRTY, FORTY, FIFTY, SIXTY, SEVENTY, EIGHTY, NINETY.",
        "Twenty, thirty, forty, fifty, sixty, seventy, eighty, ninety.",
        "Veinte, treinta, cuarenta, cincuenta, sesenta, setenta, ochenta, noventa.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 ¿Cómo se dice 30 en inglés?",
        "Thirty.",
        "Treinta.",
        "Beginner"
    ),
    SpokenPhrase(
        "🔢 APRENDE: Para combinar números, simplemente únelos → TWENTY-ONE (21), THIRTY-FIVE (35).",
        "Twenty-one. Thirty-five.",
        "Veintiuno. Treinta y cinco.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 ¿Cómo se dice 25 en inglés?",
        "Twenty-five.",
        "Veinticinco.",
        "Beginner"
    ),

    // ════════════════════════════════════════════════════════════════════════
    //  BLOQUE 5 — COLORES 🎨
    // ════════════════════════════════════════════════════════════════════════

    SpokenPhrase(
        "🔵 APRENDE: 'Azul' en inglés es → BLUE. El cielo es BLUE.",
        "Blue.",
        "Azul.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 ¿De qué color es el cielo? Dilo en inglés.",
        "The sky is blue.",
        "El cielo es azul.",
        "Beginner"
    ),
    SpokenPhrase(
        "🟡 APRENDE: 'Amarillo' en inglés es → YELLOW. El sol es YELLOW.",
        "Yellow.",
        "Amarillo.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 ¿De qué color es el sol? Dilo en inglés.",
        "The sun is yellow.",
        "El sol es amarillo.",
        "Beginner"
    ),
    SpokenPhrase(
        "🟢 APRENDE: 'Verde' en inglés es → GREEN. Las plantas son GREEN.",
        "Green.",
        "Verde.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 ¿De qué color son las plantas? Dilo en inglés.",
        "Plants are green.",
        "Las plantas son verdes.",
        "Beginner"
    ),
    SpokenPhrase(
        "🔴 APRENDE: 'Rojo' en inglés es → RED. Las manzanas son RED.",
        "Red.",
        "Rojo.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 ¿De qué color es una manzana? Dilo en inglés.",
        "An apple is red.",
        "Una manzana es roja.",
        "Beginner"
    ),
    SpokenPhrase(
        "⬜ APRENDE: 'Blanco' en inglés es → WHITE. La nieve es WHITE.",
        "White.",
        "Blanco.",
        "Beginner"
    ),
    SpokenPhrase(
        "⬛ APRENDE: 'Negro' en inglés es → BLACK. La noche es BLACK.",
        "Black.",
        "Negro.",
        "Beginner"
    ),
    SpokenPhrase(
        "🟠 APRENDE: 'Naranja' en inglés es → ORANGE. Una calabaza es ORANGE.",
        "Orange.",
        "Naranja.",
        "Beginner"
    ),
    SpokenPhrase(
        "🟣 APRENDE: 'Morado' en inglés es → PURPLE. Las uvas son PURPLE.",
        "Purple.",
        "Morado.",
        "Beginner"
    ),
    SpokenPhrase(
        "🩷 APRENDE: 'Rosado' en inglés es → PINK. Los flamencos son PINK.",
        "Pink.",
        "Rosado.",
        "Beginner"
    ),
    SpokenPhrase(
        "🟤 APRENDE: 'Marrón / Café' en inglés es → BROWN. El chocolate es BROWN.",
        "Brown.",
        "Marrón / Café.",
        "Beginner"
    ),
    SpokenPhrase(
        "🩶 APRENDE: 'Gris' en inglés es → GREY. Las nubes a veces son GREY.",
        "Grey.",
        "Gris.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎨 PREGUNTA: ¿Cuál es tu color favorito? Di: 'My favourite colour is' y el color.",
        "My favourite colour is",
        "Mi color favorito es ___.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 ¿De qué color es tu mochila? Di: 'My backpack is' y el color.",
        "My backpack is",
        "Mi mochila es ___.",
        "Beginner"
    ),

    // ════════════════════════════════════════════════════════════════════════
    //  BLOQUE 6 — DÍAS DE LA SEMANA 📅
    // ════════════════════════════════════════════════════════════════════════

    SpokenPhrase(
        "📅 APRENDE: Los días de la semana → MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY, SATURDAY, SUNDAY.",
        "Monday, Tuesday, Wednesday, Thursday, Friday, Saturday, Sunday.",
        "Lunes, martes, miércoles, jueves, viernes, sábado, domingo.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 ¿Cómo se llaman los días del fin de semana en inglés?",
        "Saturday and Sunday.",
        "Sábado y domingo.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 ¿Qué día viene después del lunes (Monday)?",
        "Tuesday comes after Monday.",
        "El martes viene después del lunes.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 ¿Cómo se dice 'Hoy es viernes' en inglés?",
        "Today is Friday.",
        "Hoy es viernes.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 ¿Cuál es el primer día de la semana en inglés?",
        "Monday is the first day of the week.",
        "El lunes es el primer día de la semana.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 ¿Cuántos días tiene la semana? Dilo en inglés.",
        "There are seven days in a week.",
        "Hay siete días en una semana.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 ¿Cuál es tu día favorito de la semana? Di: 'My favourite day is' y el día.",
        "My favourite day is",
        "Mi día favorito es ___.",
        "Beginner"
    ),

    // ════════════════════════════════════════════════════════════════════════
    //  BLOQUE 7 — MESES DEL AÑO 🗓️
    // ════════════════════════════════════════════════════════════════════════

    SpokenPhrase(
        "🗓️ APRENDE: Los primeros 3 meses → JANUARY, FEBRUARY, MARCH.",
        "January, February, March.",
        "Enero, febrero, marzo.",
        "Beginner"
    ),
    SpokenPhrase(
        "🗓️ APRENDE: Los siguientes 3 meses → APRIL, MAY, JUNE.",
        "April, May, June.",
        "Abril, mayo, junio.",
        "Beginner"
    ),
    SpokenPhrase(
        "🗓️ APRENDE: Luego vienen → JULY, AUGUST, SEPTEMBER.",
        "July, August, September.",
        "Julio, agosto, septiembre.",
        "Beginner"
    ),
    SpokenPhrase(
        "🗓️ APRENDE: Los últimos 3 meses → OCTOBER, NOVEMBER, DECEMBER.",
        "October, November, December.",
        "Octubre, noviembre, diciembre.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 ¿En qué mes es tu cumpleaños? Di: 'My birthday is in' y el mes.",
        "My birthday is in",
        "Mi cumpleaños es en ___.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 ¿Cuántos meses tiene el año? Dilo en inglés.",
        "There are twelve months in a year.",
        "Hay doce meses en un año.",
        "Beginner"
    ),

    // ════════════════════════════════════════════════════════════════════════
    //  BLOQUE 8 — FAMILIA 👨‍👩‍👧‍👦
    // ════════════════════════════════════════════════════════════════════════

    SpokenPhrase(
        "👩 APRENDE: 'Mamá / Madre' en inglés es → MUM o MOTHER.",
        "Mum. Mother.",
        "Mamá / Madre.",
        "Beginner"
    ),
    SpokenPhrase(
        "👨 APRENDE: 'Papá / Padre' en inglés es → DAD o FATHER.",
        "Dad. Father.",
        "Papá / Padre.",
        "Beginner"
    ),
    SpokenPhrase(
        "👦👧 APRENDE: 'Hermano' es → BROTHER. 'Hermana' es → SISTER.",
        "Brother and sister.",
        "Hermano y hermana.",
        "Beginner"
    ),
    SpokenPhrase(
        "👴👵 APRENDE: 'Abuelo' es → GRANDFATHER. 'Abuela' es → GRANDMOTHER.",
        "Grandfather and grandmother.",
        "Abuelo y abuela.",
        "Beginner"
    ),
    SpokenPhrase(
        "👶 APRENDE: 'Bebé' en inglés es → BABY.",
        "Baby.",
        "Bebé.",
        "Beginner"
    ),
    SpokenPhrase(
        "🧒 APRENDE: 'Amigo / Amiga' en inglés es → FRIEND.",
        "Friend.",
        "Amigo / Amiga.",
        "Beginner"
    ),
    SpokenPhrase(
        "👨‍👩‍👧 APRENDE: 'Familia' en inglés es → FAMILY.",
        "Family.",
        "Familia.",
        "Beginner"
    ),
    SpokenPhrase(
        "🧑 APRENDE: 'Tío' es → UNCLE. 'Tía' es → AUNT.",
        "Uncle and aunt.",
        "Tío y tía.",
        "Beginner"
    ),
    SpokenPhrase(
        "👦 APRENDE: 'Primo / Prima' en inglés es → COUSIN.",
        "Cousin.",
        "Primo / Prima.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 REPASO FAMILIA: ¿Cómo se dice 'Ella es mi hermana' en inglés?",
        "She is my sister.",
        "Ella es mi hermana.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 ¿Cómo se dice 'Él es mi papá' en inglés?",
        "He is my dad.",
        "Él es mi papá.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 ¿Cuántas personas hay en tu familia? Di: 'There are' + número + 'people in my family'.",
        "There are people in my family",
        "Hay ___ personas en mi familia.",
        "Beginner"
    ),

    // ════════════════════════════════════════════════════════════════════════
    //  BLOQUE 9 — ANIMALES 🐾
    // ════════════════════════════════════════════════════════════════════════

    SpokenPhrase(
        "🐶 APRENDE: 'Perro' en inglés es → DOG.",
        "Dog.",
        "Perro.",
        "Beginner"
    ),
    SpokenPhrase(
        "🐱 APRENDE: 'Gato' en inglés es → CAT.",
        "Cat.",
        "Gato.",
        "Beginner"
    ),
    SpokenPhrase(
        "🐦 APRENDE: 'Pájaro' en inglés es → BIRD.",
        "Bird.",
        "Pájaro.",
        "Beginner"
    ),
    SpokenPhrase(
        "🐠 APRENDE: 'Pez' en inglés es → FISH.",
        "Fish.",
        "Pez.",
        "Beginner"
    ),
    SpokenPhrase(
        "🐴 APRENDE: 'Caballo' en inglés es → HORSE.",
        "Horse.",
        "Caballo.",
        "Beginner"
    ),
    SpokenPhrase(
        "🐄 APRENDE: 'Vaca' en inglés es → COW.",
        "Cow.",
        "Vaca.",
        "Beginner"
    ),
    SpokenPhrase(
        "🦁 APRENDE: 'León' en inglés es → LION.",
        "Lion.",
        "León.",
        "Beginner"
    ),
    SpokenPhrase(
        "🐘 APRENDE: 'Elefante' en inglés es → ELEPHANT.",
        "Elephant.",
        "Elefante.",
        "Beginner"
    ),
    SpokenPhrase(
        "🦋 APRENDE: 'Mariposa' en inglés es → BUTTERFLY.",
        "Butterfly.",
        "Mariposa.",
        "Beginner"
    ),
    SpokenPhrase(
        "🐸 APRENDE: 'Rana' en inglés es → FROG.",
        "Frog.",
        "Rana.",
        "Beginner"
    ),
    SpokenPhrase(
        "🐷 APRENDE: 'Cerdo' en inglés es → PIG.",
        "Pig.",
        "Cerdo.",
        "Beginner"
    ),
    SpokenPhrase(
        "🐇 APRENDE: 'Conejo' en inglés es → RABBIT.",
        "Rabbit.",
        "Conejo.",
        "Beginner"
    ),
    SpokenPhrase(
        "🐢 APRENDE: 'Tortuga' en inglés es → TURTLE.",
        "Turtle.",
        "Tortuga.",
        "Beginner"
    ),
    SpokenPhrase(
        "🦆 APRENDE: 'Pato' en inglés es → DUCK.",
        "Duck.",
        "Pato.",
        "Beginner"
    ),
    SpokenPhrase(
        "🐻 APRENDE: 'Oso' en inglés es → BEAR.",
        "Bear.",
        "Oso.",
        "Beginner"
    ),
    SpokenPhrase(
        "🐒 APRENDE: 'Mono' en inglés es → MONKEY.",
        "Monkey.",
        "Mono.",
        "Beginner"
    ),
    SpokenPhrase(
        "🐍 APRENDE: 'Serpiente' en inglés es → SNAKE.",
        "Snake.",
        "Serpiente.",
        "Beginner"
    ),
    SpokenPhrase(
        "🦜 APRENDE: 'Loro' en inglés es → PARROT.",
        "Parrot.",
        "Loro.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 REPASO ANIMALES: ¿Cómo se dice 'Tengo un perro' en inglés?",
        "I have a dog.",
        "Tengo un perro.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 ¿Cómo se dice 'Me gustan los gatos' en inglés?",
        "I like cats.",
        "Me gustan los gatos.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 ¿Cuál es tu animal favorito? Di: 'My favourite animal is' y el animal.",
        "My favourite animal is",
        "Mi animal favorito es ___.",
        "Beginner"
    ),

    // ════════════════════════════════════════════════════════════════════════
    //  BLOQUE 10 — CUERPO HUMANO 🧍
    // ════════════════════════════════════════════════════════════════════════

    SpokenPhrase(
        "👤 APRENDE: 'Cabeza' en inglés es → HEAD. ¡Tócate la cabeza y repite!",
        "Head.",
        "Cabeza.",
        "Beginner"
    ),
    SpokenPhrase(
        "👀 APRENDE: 'Ojos' en inglés es → EYES.",
        "Eyes.",
        "Ojos.",
        "Beginner"
    ),
    SpokenPhrase(
        "👃 APRENDE: 'Nariz' en inglés es → NOSE.",
        "Nose.",
        "Nariz.",
        "Beginner"
    ),
    SpokenPhrase(
        "👄 APRENDE: 'Boca' en inglés es → MOUTH.",
        "Mouth.",
        "Boca.",
        "Beginner"
    ),
    SpokenPhrase(
        "👂 APRENDE: 'Orejas' en inglés es → EARS.",
        "Ears.",
        "Orejas.",
        "Beginner"
    ),
    SpokenPhrase(
        "🤲 APRENDE: 'Manos' en inglés es → HANDS.",
        "Hands.",
        "Manos.",
        "Beginner"
    ),
    SpokenPhrase(
        "🦶 APRENDE: 'Pies' en inglés es → FEET.",
        "Feet.",
        "Pies.",
        "Beginner"
    ),
    SpokenPhrase(
        "❤️ APRENDE: 'Corazón' en inglés es → HEART.",
        "Heart.",
        "Corazón.",
        "Beginner"
    ),
    SpokenPhrase(
        "💪 APRENDE: 'Brazo' en inglés es → ARM.",
        "Arm.",
        "Brazo.",
        "Beginner"
    ),
    SpokenPhrase(
        "🦵 APRENDE: 'Pierna' en inglés es → LEG.",
        "Leg.",
        "Pierna.",
        "Beginner"
    ),
    SpokenPhrase(
        "🫦 APRENDE: 'Dientes' en inglés es → TEETH. Un solo diente es → TOOTH.",
        "Teeth. Tooth.",
        "Dientes. Diente.",
        "Beginner"
    ),
    SpokenPhrase(
        "💇 APRENDE: 'Cabello / Pelo' en inglés es → HAIR.",
        "Hair.",
        "Cabello / Pelo.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 Señala tu nariz y di su nombre en inglés.",
        "Nose.",
        "Nariz.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 ¿Cuántos ojos tienes? Di la respuesta en inglés.",
        "I have two eyes.",
        "Tengo dos ojos.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 ¿De qué color es tu cabello? Di: 'My hair is' y el color.",
        "My hair is",
        "Mi cabello es ___.",
        "Beginner"
    ),

    // ════════════════════════════════════════════════════════════════════════
    //  BLOQUE 11 — ROPA 👗
    // ════════════════════════════════════════════════════════════════════════

    SpokenPhrase(
        "👕 APRENDE: 'Camiseta' en inglés es → T-SHIRT.",
        "T-shirt.",
        "Camiseta.",
        "Beginner"
    ),
    SpokenPhrase(
        "👖 APRENDE: 'Pantalón' en inglés es → PANTS o TROUSERS.",
        "Pants. Trousers.",
        "Pantalón.",
        "Beginner"
    ),
    SpokenPhrase(
        "👟 APRENDE: 'Zapatos' en inglés es → SHOES.",
        "Shoes.",
        "Zapatos.",
        "Beginner"
    ),
    SpokenPhrase(
        "🧦 APRENDE: 'Calcetines' en inglés es → SOCKS.",
        "Socks.",
        "Calcetines.",
        "Beginner"
    ),
    SpokenPhrase(
        "🧢 APRENDE: 'Gorra / Sombrero' en inglés es → HAT o CAP.",
        "Hat. Cap.",
        "Sombrero / Gorra.",
        "Beginner"
    ),
    SpokenPhrase(
        "🧥 APRENDE: 'Abrigo / Chaqueta' en inglés es → COAT o JACKET.",
        "Coat. Jacket.",
        "Abrigo / Chaqueta.",
        "Beginner"
    ),
    SpokenPhrase(
        "👗 APRENDE: 'Vestido' en inglés es → DRESS.",
        "Dress.",
        "Vestido.",
        "Beginner"
    ),
    SpokenPhrase(
        "🩳 APRENDE: 'Shorts / Bermuda' en inglés es → SHORTS.",
        "Shorts.",
        "Shorts.",
        "Beginner"
    ),
    SpokenPhrase(
        "🧣 APRENDE: 'Bufanda' en inglés es → SCARF.",
        "Scarf.",
        "Bufanda.",
        "Beginner"
    ),
    SpokenPhrase(
        "🧤 APRENDE: 'Guantes' en inglés es → GLOVES.",
        "Gloves.",
        "Guantes.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 REPASO ROPA: ¿Tienes camiseta? Di: 'I am wearing a t-shirt'.",
        "I am wearing a t-shirt.",
        "Estoy usando una camiseta.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 ¿De qué color son tus zapatos? Di: 'My shoes are' y el color.",
        "My shoes are",
        "Mis zapatos son ___.",
        "Beginner"
    ),

    // ════════════════════════════════════════════════════════════════════════
    //  BLOQUE 12 — COMIDA Y BEBIDA 🍎
    // ════════════════════════════════════════════════════════════════════════

    SpokenPhrase(
        "💧 APRENDE: 'Agua' en inglés es → WATER.",
        "Water.",
        "Agua.",
        "Beginner"
    ),
    SpokenPhrase(
        "🥛 APRENDE: 'Leche' en inglés es → MILK.",
        "Milk.",
        "Leche.",
        "Beginner"
    ),
    SpokenPhrase(
        "🍞 APRENDE: 'Pan' en inglés es → BREAD.",
        "Bread.",
        "Pan.",
        "Beginner"
    ),
    SpokenPhrase(
        "🍚 APRENDE: 'Arroz' en inglés es → RICE.",
        "Rice.",
        "Arroz.",
        "Beginner"
    ),
    SpokenPhrase(
        "🍎 APRENDE: 'Manzana' en inglés es → APPLE.",
        "Apple.",
        "Manzana.",
        "Beginner"
    ),
    SpokenPhrase(
        "🍌 APRENDE: 'Banana / Plátano' en inglés es → BANANA.",
        "Banana.",
        "Banana / Plátano.",
        "Beginner"
    ),
    SpokenPhrase(
        "🥚 APRENDE: 'Huevo' en inglés es → EGG.",
        "Egg.",
        "Huevo.",
        "Beginner"
    ),
    SpokenPhrase(
        "🍗 APRENDE: 'Pollo' en inglés es → CHICKEN.",
        "Chicken.",
        "Pollo.",
        "Beginner"
    ),
    SpokenPhrase(
        "🍕 APRENDE: 'Pizza' en inglés es → PIZZA. ¡Igual que en español!",
        "Pizza.",
        "Pizza.",
        "Beginner"
    ),
    SpokenPhrase(
        "🍪 APRENDE: 'Galleta' en inglés es → COOKIE o BISCUIT.",
        "Cookie. Biscuit.",
        "Galleta.",
        "Beginner"
    ),
    SpokenPhrase(
        "🍊 APRENDE: 'Naranja' (fruta) en inglés es → ORANGE.",
        "Orange.",
        "Naranja.",
        "Beginner"
    ),
    SpokenPhrase(
        "🍇 APRENDE: 'Uvas' en inglés es → GRAPES.",
        "Grapes.",
        "Uvas.",
        "Beginner"
    ),
    SpokenPhrase(
        "🥕 APRENDE: 'Zanahoria' en inglés es → CARROT.",
        "Carrot.",
        "Zanahoria.",
        "Beginner"
    ),
    SpokenPhrase(
        "🥔 APRENDE: 'Papa / Patata' en inglés es → POTATO.",
        "Potato.",
        "Papa / Patata.",
        "Beginner"
    ),
    SpokenPhrase(
        "🍅 APRENDE: 'Tomate' en inglés es → TOMATO.",
        "Tomato.",
        "Tomate.",
        "Beginner"
    ),
    SpokenPhrase(
        "🍫 APRENDE: 'Chocolate' en inglés es → CHOCOLATE. ¡Igual!",
        "Chocolate.",
        "Chocolate.",
        "Beginner"
    ),
    SpokenPhrase(
        "🧃 APRENDE: 'Jugo / Zumo' en inglés es → JUICE.",
        "Juice.",
        "Jugo / Zumo.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 Tienes hambre. Pide una manzana en inglés.",
        "I want an apple, please.",
        "Quiero una manzana, por favor.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 ¿Cuál es tu comida favorita? Di: 'My favourite food is' y la comida.",
        "My favourite food is",
        "Mi comida favorita es ___.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 ¿Cuál es tu fruta favorita? Di: 'My favourite fruit is' y la fruta.",
        "My favourite fruit is",
        "Mi fruta favorita es ___.",
        "Beginner"
    ),

    // ════════════════════════════════════════════════════════════════════════
    //  BLOQUE 13 — OBJETOS DEL AULA 🎒
    // ════════════════════════════════════════════════════════════════════════

    SpokenPhrase(
        "📚 APRENDE: 'Libro' en inglés es → BOOK.",
        "Book.",
        "Libro.",
        "Beginner"
    ),
    SpokenPhrase(
        "✏️ APRENDE: 'Lápiz' en inglés es → PENCIL.",
        "Pencil.",
        "Lápiz.",
        "Beginner"
    ),
    SpokenPhrase(
        "🖊️ APRENDE: 'Bolígrafo' en inglés es → PEN.",
        "Pen.",
        "Bolígrafo.",
        "Beginner"
    ),
    SpokenPhrase(
        "🗑️ APRENDE: 'Borrador' en inglés es → ERASER.",
        "Eraser.",
        "Borrador.",
        "Beginner"
    ),
    SpokenPhrase(
        "📏 APRENDE: 'Regla' en inglés es → RULER.",
        "Ruler.",
        "Regla.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎒 APRENDE: 'Mochila' en inglés es → BACKPACK.",
        "Backpack.",
        "Mochila.",
        "Beginner"
    ),
    SpokenPhrase(
        "📐 APRENDE: 'Tijeras' en inglés es → SCISSORS.",
        "Scissors.",
        "Tijeras.",
        "Beginner"
    ),
    SpokenPhrase(
        "🖥️ APRENDE: 'Mesa / Escritorio' en inglés es → DESK o TABLE.",
        "Desk. Table.",
        "Mesa / Escritorio.",
        "Beginner"
    ),
    SpokenPhrase(
        "🪑 APRENDE: 'Silla' en inglés es → CHAIR.",
        "Chair.",
        "Silla.",
        "Beginner"
    ),
    SpokenPhrase(
        "🟫 APRENDE: 'Pizarrón' en inglés es → BOARD o BLACKBOARD.",
        "Board. Blackboard.",
        "Pizarrón.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎨 APRENDE: 'Crayones' en inglés es → CRAYONS.",
        "Crayons.",
        "Crayones.",
        "Beginner"
    ),
    SpokenPhrase(
        "📓 APRENDE: 'Cuaderno' en inglés es → NOTEBOOK.",
        "Notebook.",
        "Cuaderno.",
        "Beginner"
    ),
    SpokenPhrase(
        "🖥️ APRENDE: 'Computador' en inglés es → COMPUTER.",
        "Computer.",
        "Computador.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 REPASO AULA: Señala tu mochila y di su nombre en inglés.",
        "Backpack.",
        "Mochila.",
        "Beginner"
    ),

    // ════════════════════════════════════════════════════════════════════════
    //  BLOQUE 14 — VERBO TO BE (SER / ESTAR) 🔤
    // ════════════════════════════════════════════════════════════════════════

    SpokenPhrase(
        "🔤 APRENDE: 'Yo soy / Yo estoy' en inglés es → I AM.",
        "I am.",
        "Yo soy / Yo estoy.",
        "Beginner"
    ),
    SpokenPhrase(
        "🔤 APRENDE: 'Él es / Ella es' en inglés es → HE IS / SHE IS.",
        "He is. She is.",
        "Él es / Ella es.",
        "Beginner"
    ),
    SpokenPhrase(
        "🔤 APRENDE: 'Nosotros somos' en inglés es → WE ARE.",
        "We are.",
        "Nosotros somos.",
        "Beginner"
    ),
    SpokenPhrase(
        "🔤 APRENDE: 'Tú eres / Ustedes son' en inglés es → YOU ARE.",
        "You are.",
        "Tú eres / Ustedes son.",
        "Beginner"
    ),
    SpokenPhrase(
        "🔤 APRENDE: 'Ellos son' en inglés es → THEY ARE.",
        "They are.",
        "Ellos son.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 Completa: I ___ happy. (Estoy feliz)",
        "I am happy.",
        "Estoy feliz.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 Completa: She ___ my friend. (Ella es mi amiga)",
        "She is my friend.",
        "Ella es mi amiga.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 ¿Cómo preguntas '¿Estás bien?' en inglés?",
        "Are you okay?",
        "¿Estás bien?",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 Alguien te pregunta 'Are you a student?' Responde que sí.",
        "Yes, I am a student.",
        "Sí, soy estudiante.",
        "Beginner"
    ),
    SpokenPhrase(
        "🔤 APRENDE: Para decir 'NO soy / NO estoy', usa → I AM NOT.",
        "I am not.",
        "No soy / No estoy.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 Alguien te pregunta si eres el maestro. Responde que no en inglés.",
        "No, I am not the teacher.",
        "No, no soy el maestro.",
        "Beginner"
    ),

    // ════════════════════════════════════════════════════════════════════════
    //  BLOQUE 15 — POSESIVOS 📌
    // ════════════════════════════════════════════════════════════════════════

    SpokenPhrase(
        "📌 APRENDE: 'Mi' en inglés es → MY. Ejemplo: MY BOOK = Mi libro.",
        "My. My book.",
        "Mi. Mi libro.",
        "Beginner"
    ),
    SpokenPhrase(
        "📌 APRENDE: 'Tu' en inglés es → YOUR. Ejemplo: YOUR NAME = Tu nombre.",
        "Your. Your name.",
        "Tu. Tu nombre.",
        "Beginner"
    ),
    SpokenPhrase(
        "📌 APRENDE: 'Su' de un niño → HIS. 'Su' de una niña → HER.",
        "His. Her.",
        "Su (de él). Su (de ella).",
        "Beginner"
    ),
    SpokenPhrase(
        "📌 APRENDE: 'Nuestro' en inglés es → OUR. Ejemplo: OUR SCHOOL = Nuestra escuela.",
        "Our. Our school.",
        "Nuestro. Nuestra escuela.",
        "Beginner"
    ),
    SpokenPhrase(
        "📌 APRENDE: 'Su' de ellos → THEIR. Ejemplo: THEIR BOOKS = Sus libros.",
        "Their. Their books.",
        "Sus libros.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 REPASO POSESIVOS: ¿Cómo dices 'Mi mochila' en inglés?",
        "My backpack.",
        "Mi mochila.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 ¿Cómo dices 'Su perro' (de él) en inglés?",
        "His dog.",
        "Su perro (de él).",
        "Beginner"
    ),

    // ════════════════════════════════════════════════════════════════════════
    //  BLOQUE 16 — ME GUSTA / NO ME GUSTA ❤️
    // ════════════════════════════════════════════════════════════════════════

    SpokenPhrase(
        "❤️ APRENDE: 'Me gusta' en inglés es → I LIKE. Ejemplo: I LIKE DOGS.",
        "I like dogs.",
        "Me gustan los perros.",
        "Beginner"
    ),
    SpokenPhrase(
        "💔 APRENDE: 'No me gusta' en inglés es → I DO NOT LIKE.",
        "I do not like rain.",
        "No me gusta la lluvia.",
        "Beginner"
    ),
    SpokenPhrase(
        "💖 APRENDE: 'Me encanta' en inglés es → I LOVE. Ejemplo: I LOVE PIZZA.",
        "I love pizza.",
        "Me encanta la pizza.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 ¿Qué cosa te gusta mucho? Di: 'I love' y lo que te gusta.",
        "I love",
        "Me encanta ___.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 ¿Hay algo que no te guste? Di: 'I do not like' y lo que no te gusta.",
        "I do not like",
        "No me gusta ___.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 Di si te gustan los animales: 'I like animals'.",
        "I like animals.",
        "Me gustan los animales.",
        "Beginner"
    ),

    // ════════════════════════════════════════════════════════════════════════
    //  BLOQUE 17 — SENTIMIENTOS Y ESTADOS 😊
    // ════════════════════════════════════════════════════════════════════════

    SpokenPhrase(
        "😊 APRENDE: 'Estoy feliz' en inglés es → I AM HAPPY.",
        "I am happy.",
        "Estoy feliz.",
        "Beginner"
    ),
    SpokenPhrase(
        "😢 APRENDE: 'Estoy triste' en inglés es → I AM SAD.",
        "I am sad.",
        "Estoy triste.",
        "Beginner"
    ),
    SpokenPhrase(
        "😴 APRENDE: 'Estoy cansado/a' en inglés es → I AM TIRED.",
        "I am tired.",
        "Estoy cansado/a.",
        "Beginner"
    ),
    SpokenPhrase(
        "🤩 APRENDE: 'Estoy emocionado/a' en inglés es → I AM EXCITED.",
        "I am excited.",
        "Estoy emocionado/a.",
        "Beginner"
    ),
    SpokenPhrase(
        "😱 APRENDE: 'Tengo miedo' en inglés es → I AM SCARED.",
        "I am scared.",
        "Tengo miedo.",
        "Beginner"
    ),
    SpokenPhrase(
        "🤒 APRENDE: 'Estoy enfermo/a' en inglés es → I AM SICK.",
        "I am sick.",
        "Estoy enfermo/a.",
        "Beginner"
    ),
    SpokenPhrase(
        "🍽️ APRENDE: 'Tengo hambre' en inglés es → I AM HUNGRY.",
        "I am hungry.",
        "Tengo hambre.",
        "Beginner"
    ),
    SpokenPhrase(
        "💧 APRENDE: 'Tengo sed' en inglés es → I AM THIRSTY.",
        "I am thirsty.",
        "Tengo sed.",
        "Beginner"
    ),
    SpokenPhrase(
        "🥶🥵 APRENDE: 'Tengo frío' = I AM COLD. 'Tengo calor' = I AM HOT.",
        "I am cold. I am hot.",
        "Tengo frío. Tengo calor.",
        "Beginner"
    ),
    SpokenPhrase(
        "😠 APRENDE: 'Estoy enojado/a' en inglés es → I AM ANGRY.",
        "I am angry.",
        "Estoy enojado/a.",
        "Beginner"
    ),
    SpokenPhrase(
        "😮 APRENDE: 'Estoy sorprendido/a' en inglés es → I AM SURPRISED.",
        "I am surprised.",
        "Estoy sorprendido/a.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 REPASO SENTIMIENTOS: ¿Cómo te sientes hoy? Di: 'Today I am' y tu sentimiento.",
        "Today I am",
        "Hoy estoy ___.",
        "Beginner"
    ),

    // ════════════════════════════════════════════════════════════════════════
    //  BLOQUE 18 — LUGARES 🏫
    // ════════════════════════════════════════════════════════════════════════

    SpokenPhrase(
        "🏫 APRENDE: 'Escuela' en inglés es → SCHOOL.",
        "School.",
        "Escuela.",
        "Beginner"
    ),
    SpokenPhrase(
        "🏠 APRENDE: 'Casa' en inglés es → HOUSE o HOME.",
        "House. Home.",
        "Casa.",
        "Beginner"
    ),
    SpokenPhrase(
        "🏥 APRENDE: 'Hospital' en inglés es → HOSPITAL.",
        "Hospital.",
        "Hospital.",
        "Beginner"
    ),
    SpokenPhrase(
        "🌳 APRENDE: 'Parque' en inglés es → PARK.",
        "Park.",
        "Parque.",
        "Beginner"
    ),
    SpokenPhrase(
        "🛒 APRENDE: 'Supermercado / Tienda' en inglés es → SUPERMARKET o SHOP.",
        "Supermarket. Shop.",
        "Supermercado / Tienda.",
        "Beginner"
    ),
    SpokenPhrase(
        "📚 APRENDE: 'Biblioteca' en inglés es → LIBRARY.",
        "Library.",
        "Biblioteca.",
        "Beginner"
    ),
    SpokenPhrase(
        "🍽️ APRENDE: 'Restaurante' en inglés es → RESTAURANT.",
        "Restaurant.",
        "Restaurante.",
        "Beginner"
    ),
    SpokenPhrase(
        "⛪ APRENDE: 'Iglesia' en inglés es → CHURCH.",
        "Church.",
        "Iglesia.",
        "Beginner"
    ),
    SpokenPhrase(
        "🏖️ APRENDE: 'Playa' en inglés es → BEACH.",
        "Beach.",
        "Playa.",
        "Beginner"
    ),
    SpokenPhrase(
        "🏔️ APRENDE: 'Montaña' en inglés es → MOUNTAIN.",
        "Mountain.",
        "Montaña.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 REPASO LUGARES: ¿Dónde estudias? Di: 'I study at school'.",
        "I study at school.",
        "Estudio en la escuela.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 ¿Dónde vives? Di: 'I live at home'.",
        "I live at home.",
        "Vivo en casa.",
        "Beginner"
    ),

    // ════════════════════════════════════════════════════════════════════════
    //  BLOQUE 19 — PREGUNTAS ÚTILES ❓
    // ════════════════════════════════════════════════════════════════════════

    SpokenPhrase(
        "🚽 APRENDE: Para preguntar dónde está el baño → WHERE IS THE BATHROOM?",
        "Where is the bathroom?",
        "¿Dónde está el baño?",
        "Beginner"
    ),
    SpokenPhrase(
        "💰 APRENDE: Para preguntar el precio → HOW MUCH DOES IT COST?",
        "How much does it cost?",
        "¿Cuánto cuesta?",
        "Beginner"
    ),
    SpokenPhrase(
        "🔁 APRENDE: Si no entendiste, di → CAN YOU REPEAT, PLEASE?",
        "Can you repeat, please?",
        "¿Puedes repetir, por favor?",
        "Beginner"
    ),
    SpokenPhrase(
        "❓ APRENDE: Si no sabes algo, di → I DO NOT KNOW.",
        "I do not know.",
        "No sé.",
        "Beginner"
    ),
    SpokenPhrase(
        "🤔 APRENDE: Para preguntar qué significa algo → WHAT DOES THIS MEAN?",
        "What does this mean?",
        "¿Qué significa esto?",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 Estás en una tienda. ¿Cómo preguntas el precio de un juguete en inglés?",
        "How much does it cost?",
        "¿Cuánto cuesta?",
        "Beginner"
    ),
    SpokenPhrase(
        "❓ APRENDE: Para preguntar dónde está algo → WHERE IS THE ___?",
        "Where is the",
        "¿Dónde está el / la ___?",
        "Beginner"
    ),
    SpokenPhrase(
        "❓ APRENDE: Para preguntar la hora → WHAT TIME IS IT?",
        "What time is it?",
        "¿Qué hora es?",
        "Beginner"
    ),

    // ════════════════════════════════════════════════════════════════════════
    //  BLOQUE 20 — FRASES MUY ÚTILES ⭐
    // ════════════════════════════════════════════════════════════════════════

    SpokenPhrase(
        "⭐ APRENDE: '¡Muy bien! ¡Excelente!' en inglés es → VERY GOOD! GREAT! EXCELLENT!",
        "Very good! Great! Excellent!",
        "¡Muy bien! ¡Genial! ¡Excelente!",
        "Beginner"
    ),
    SpokenPhrase(
        "🙋 APRENDE: 'Yo también' en inglés es → ME TOO!",
        "Me too!",
        "¡Yo también!",
        "Beginner"
    ),
    SpokenPhrase(
        "🏃 APRENDE: '¡Vamos!' en inglés es → LET'S GO!",
        "Let's go!",
        "¡Vamos!",
        "Beginner"
    ),
    SpokenPhrase(
        "👋 APRENDE: 'Hasta luego' = SEE YOU LATER. 'Hasta mañana' = SEE YOU TOMORROW.",
        "See you later! See you tomorrow!",
        "¡Hasta luego! ¡Hasta mañana!",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 Tu maestra hizo algo muy bien. ¿Cómo le dices '¡Excelente!' en inglés?",
        "Excellent! Very good!",
        "¡Excelente! ¡Muy bien!",
        "Beginner"
    ),

    // ════════════════════════════════════════════════════════════════════════
    //  BLOQUE 21 — EL ABECEDARIO 🔤
    // ════════════════════════════════════════════════════════════════════════

    SpokenPhrase(
        "🔤 APRENDE: Las primeras letras del abecedario inglés → A, B, C, D, E, F, G.",
        "A, B, C, D, E, F, G.",
        "A, B, C, D, E, F, G.",
        "Beginner"
    ),
    SpokenPhrase(
        "🔤 APRENDE: H, I, J, K, L, M, N. ¡Repítelas!",
        "H, I, J, K, L, M, N.",
        "H, I, J, K, L, M, N.",
        "Beginner"
    ),
    SpokenPhrase(
        "🔤 APRENDE: O, P, Q, R, S, T, U. ¡Repítelas!",
        "O, P, Q, R, S, T, U.",
        "O, P, Q, R, S, T, U.",
        "Beginner"
    ),
    SpokenPhrase(
        "🔤 APRENDE: Las últimas letras → V, W, X, Y, Z. ¡Repítelas!",
        "V, W, X, Y, Z.",
        "V, W, X, Y, Z.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 ¿Cuántas letras tiene el abecedario inglés? Di: 'There are twenty-six letters in the English alphabet'.",
        "There are twenty-six letters in the English alphabet.",
        "El abecedario inglés tiene veintiseis letras.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 ¿Cómo se deletrea CAT en inglés? Di las letras: C - A - T.",
        "C, A, T. Cat.",
        "C, A, T. Gato.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 ¿Cómo se deletrea DOG en inglés? Di las letras: D - O - G.",
        "D, O, G. Dog.",
        "D, O, G. Perro.",
        "Beginner"
    ),

    // ════════════════════════════════════════════════════════════════════════
    //  BLOQUE 22 — FIGURAS GEOMÉTRICAS 🔵
    // ════════════════════════════════════════════════════════════════════════

    SpokenPhrase(
        "🔵 APRENDE: 'Círculo' en inglés es → CIRCLE.",
        "Circle.",
        "Círculo.",
        "Beginner"
    ),
    SpokenPhrase(
        "🔺 APRENDE: 'Triángulo' en inglés es → TRIANGLE.",
        "Triangle.",
        "Triángulo.",
        "Beginner"
    ),
    SpokenPhrase(
        "🟦 APRENDE: 'Cuadrado' en inglés es → SQUARE.",
        "Square.",
        "Cuadrado.",
        "Beginner"
    ),
    SpokenPhrase(
        "▬ APRENDE: 'Rectángulo' en inglés es → RECTANGLE.",
        "Rectangle.",
        "Rectángulo.",
        "Beginner"
    ),
    SpokenPhrase(
        "⭐ APRENDE: 'Estrella' en inglés es → STAR.",
        "Star.",
        "Estrella.",
        "Beginner"
    ),
    SpokenPhrase(
        "❤️ APRENDE: 'Corazón' (forma) en inglés es → HEART.",
        "Heart.",
        "Corazón.",
        "Beginner"
    ),
    SpokenPhrase(
        "🔷 APRENDE: 'Diamante / Rombo' en inglés es → DIAMOND.",
        "Diamond.",
        "Diamante / Rombo.",
        "Beginner"
    ),
    SpokenPhrase(
        "🔶 APRENDE: 'Óvalo' en inglés es → OVAL.",
        "Oval.",
        "Óvalo.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 REPASO FIGURAS: ¿Cómo se llama esta figura? (señalando un triángulo) → Di en inglés.",
        "Triangle.",
        "Triángulo.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 ¿Cuántos lados tiene un rectángulo? Di: 'A rectangle has four sides'.",
        "A rectangle has four sides.",
        "Un rectángulo tiene cuatro lados.",
        "Beginner"
    ),

    // ════════════════════════════════════════════════════════════════════════
    //  BLOQUE 23 — CLIMA Y ESTACIONES 🌤️
    // ════════════════════════════════════════════════════════════════════════

    SpokenPhrase(
        "☀️ APRENDE: 'Soleado / Hace sol' en inglés es → IT IS SUNNY.",
        "It is sunny.",
        "Hace sol / Está soleado.",
        "Beginner"
    ),
    SpokenPhrase(
        "🌧️ APRENDE: 'Está lloviendo' en inglés es → IT IS RAINING.",
        "It is raining.",
        "Está lloviendo.",
        "Beginner"
    ),
    SpokenPhrase(
        "❄️ APRENDE: 'Está nevando' en inglés es → IT IS SNOWING.",
        "It is snowing.",
        "Está nevando.",
        "Beginner"
    ),
    SpokenPhrase(
        "💨 APRENDE: 'Hace viento' en inglés es → IT IS WINDY.",
        "It is windy.",
        "Hace viento.",
        "Beginner"
    ),
    SpokenPhrase(
        "☁️ APRENDE: 'Está nublado' en inglés es → IT IS CLOUDY.",
        "It is cloudy.",
        "Está nublado.",
        "Beginner"
    ),
    SpokenPhrase(
        "🌡️ APRENDE: 'Hace calor' = IT IS HOT. 'Hace frío' = IT IS COLD.",
        "It is hot. It is cold.",
        "Hace calor. Hace frío.",
        "Beginner"
    ),
    SpokenPhrase(
        "🌸 APRENDE: Las cuatro estaciones en inglés → SPRING, SUMMER, AUTUMN, WINTER.",
        "Spring, summer, autumn, winter.",
        "Primavera, verano, otoño, invierno.",
        "Beginner"
    ),
    SpokenPhrase(
        "☀️ APRENDE: La estación caliente es → SUMMER (verano).",
        "Summer.",
        "Verano.",
        "Beginner"
    ),
    SpokenPhrase(
        "❄️ APRENDE: La estación fría es → WINTER (invierno).",
        "Winter.",
        "Invierno.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 Mira por la ventana. ¿Cómo está el clima? Di: 'Today it is' y el clima.",
        "Today it is",
        "Hoy está ___.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 ¿Cuál es tu estación favorita? Di: 'My favourite season is' y la estación.",
        "My favourite season is",
        "Mi estación favorita es ___.",
        "Beginner"
    ),

    // ════════════════════════════════════════════════════════════════════════
    //  BLOQUE 24 — LA HORA ⏰
    // ════════════════════════════════════════════════════════════════════════

    SpokenPhrase(
        "⏰ APRENDE: Para decir la hora exacta → IT IS + número + O'CLOCK. Ejemplo: IT IS THREE O'CLOCK.",
        "It is three o'clock.",
        "Son las tres en punto.",
        "Beginner"
    ),
    SpokenPhrase(
        "⏰ APRENDE: Para decir 'y media' → IT IS HALF PAST + número. Ejemplo: HALF PAST TWO = las 2:30.",
        "It is half past two.",
        "Son las dos y media.",
        "Beginner"
    ),
    SpokenPhrase(
        "⏰ APRENDE: Para decir 'y cuarto' → IT IS QUARTER PAST + número. Ejemplo: QUARTER PAST ONE = 1:15.",
        "It is quarter past one.",
        "Es la una y cuarto.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 ¿Cómo dices 'Son las cinco en punto' en inglés?",
        "It is five o'clock.",
        "Son las cinco en punto.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 ¿A qué hora te levantas? Di: 'I wake up at' y la hora.",
        "I wake up at",
        "Me levanto a las ___.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 ¿A qué hora empiezan tus clases? Di: 'School starts at' y la hora.",
        "School starts at",
        "Las clases empiezan a las ___.",
        "Beginner"
    ),

    // ════════════════════════════════════════════════════════════════════════
    //  BLOQUE 25 — TRANSPORTE 🚗
    // ════════════════════════════════════════════════════════════════════════

    SpokenPhrase(
        "🚗 APRENDE: 'Carro / Coche' en inglés es → CAR.",
        "Car.",
        "Carro / Coche.",
        "Beginner"
    ),
    SpokenPhrase(
        "🚌 APRENDE: 'Autobús / Bus' en inglés es → BUS.",
        "Bus.",
        "Autobús / Bus.",
        "Beginner"
    ),
    SpokenPhrase(
        "🚲 APRENDE: 'Bicicleta' en inglés es → BICYCLE o BIKE.",
        "Bicycle. Bike.",
        "Bicicleta.",
        "Beginner"
    ),
    SpokenPhrase(
        "✈️ APRENDE: 'Avión' en inglés es → PLANE o AEROPLANE.",
        "Plane. Aeroplane.",
        "Avión.",
        "Beginner"
    ),
    SpokenPhrase(
        "🚂 APRENDE: 'Tren' en inglés es → TRAIN.",
        "Train.",
        "Tren.",
        "Beginner"
    ),
    SpokenPhrase(
        "🚢 APRENDE: 'Barco' en inglés es → BOAT o SHIP.",
        "Boat. Ship.",
        "Barco.",
        "Beginner"
    ),
    SpokenPhrase(
        "🏍️ APRENDE: 'Moto / Motocicleta' en inglés es → MOTORBIKE.",
        "Motorbike.",
        "Moto / Motocicleta.",
        "Beginner"
    ),
    SpokenPhrase(
        "🚕 APRENDE: 'Taxi' en inglés es → TAXI. ¡Igual que en español!",
        "Taxi.",
        "Taxi.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 REPASO TRANSPORTE: ¿Cómo vas a la escuela? Di: 'I go to school by' y el transporte.",
        "I go to school by",
        "Voy a la escuela en ___.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 ¿Cuál es tu transporte favorito? Di: 'My favourite transport is' y el medio.",
        "My favourite transport is",
        "Mi transporte favorito es ___.",
        "Beginner"
    ),

    // ════════════════════════════════════════════════════════════════════════
    //  BLOQUE 26 — VERBOS DE ACCIÓN 🏃
    // ════════════════════════════════════════════════════════════════════════

    SpokenPhrase(
        "🏃 APRENDE: 'Correr' en inglés es → RUN. 'Estoy corriendo' → I AM RUNNING.",
        "Run. I am running.",
        "Correr. Estoy corriendo.",
        "Beginner"
    ),
    SpokenPhrase(
        "🦘 APRENDE: 'Saltar' en inglés es → JUMP. 'Estoy saltando' → I AM JUMPING.",
        "Jump. I am jumping.",
        "Saltar. Estoy saltando.",
        "Beginner"
    ),
    SpokenPhrase(
        "🍴 APRENDE: 'Comer' en inglés es → EAT. 'Estoy comiendo' → I AM EATING.",
        "Eat. I am eating.",
        "Comer. Estoy comiendo.",
        "Beginner"
    ),
    SpokenPhrase(
        "💧 APRENDE: 'Beber / Tomar' en inglés es → DRINK. 'Estoy bebiendo' → I AM DRINKING.",
        "Drink. I am drinking.",
        "Beber. Estoy bebiendo.",
        "Beginner"
    ),
    SpokenPhrase(
        "😴 APRENDE: 'Dormir' en inglés es → SLEEP. 'Estoy durmiendo' → I AM SLEEPING.",
        "Sleep. I am sleeping.",
        "Dormir. Estoy durmiendo.",
        "Beginner"
    ),
    SpokenPhrase(
        "🚶 APRENDE: 'Caminar' en inglés es → WALK. 'Estoy caminando' → I AM WALKING.",
        "Walk. I am walking.",
        "Caminar. Estoy caminando.",
        "Beginner"
    ),
    SpokenPhrase(
        "🗣️ APRENDE: 'Hablar' en inglés es → TALK o SPEAK. 'Estoy hablando' → I AM TALKING.",
        "Talk. I am talking.",
        "Hablar. Estoy hablando.",
        "Beginner"
    ),
    SpokenPhrase(
        "👂 APRENDE: 'Escuchar' en inglés es → LISTEN. 'Estoy escuchando' → I AM LISTENING.",
        "Listen. I am listening.",
        "Escuchar. Estoy escuchando.",
        "Beginner"
    ),
    SpokenPhrase(
        "📝 APRENDE: 'Escribir' en inglés es → WRITE. 'Estoy escribiendo' → I AM WRITING.",
        "Write. I am writing.",
        "Escribir. Estoy escribiendo.",
        "Beginner"
    ),
    SpokenPhrase(
        "📖 APRENDE: 'Leer' en inglés es → READ. 'Estoy leyendo' → I AM READING.",
        "Read. I am reading.",
        "Leer. Estoy leyendo.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎨 APRENDE: 'Dibujar / Pintar' en inglés es → DRAW. 'Estoy dibujando' → I AM DRAWING.",
        "Draw. I am drawing.",
        "Dibujar. Estoy dibujando.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎮 APRENDE: 'Jugar' en inglés es → PLAY. 'Estoy jugando' → I AM PLAYING.",
        "Play. I am playing.",
        "Jugar. Estoy jugando.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 REPASO VERBOS: ¿Qué estás haciendo ahora? Di: 'I am learning English'.",
        "I am learning English.",
        "Estoy aprendiendo inglés.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 Di en inglés 'Me gusta jugar en el parque'.",
        "I like to play in the park.",
        "Me gusta jugar en el parque.",
        "Beginner"
    ),

    // ════════════════════════════════════════════════════════════════════════
    //  BLOQUE 27 — INSTRUCCIONES DEL AULA 📢
    // ════════════════════════════════════════════════════════════════════════

    SpokenPhrase(
        "📢 APRENDE: La maestra dice 'SIT DOWN' → significa 'Siéntate'. ¡Repítelo!",
        "Sit down.",
        "Siéntate.",
        "Beginner"
    ),
    SpokenPhrase(
        "📢 APRENDE: La maestra dice 'STAND UP' → significa 'Levántate'. ¡Repítelo!",
        "Stand up.",
        "Levántate.",
        "Beginner"
    ),
    SpokenPhrase(
        "📢 APRENDE: La maestra dice 'OPEN YOUR BOOK' → significa 'Abre tu libro'. ¡Repítelo!",
        "Open your book.",
        "Abre tu libro.",
        "Beginner"
    ),
    SpokenPhrase(
        "📢 APRENDE: La maestra dice 'CLOSE YOUR BOOK' → significa 'Cierra tu libro'. ¡Repítelo!",
        "Close your book.",
        "Cierra tu libro.",
        "Beginner"
    ),
    SpokenPhrase(
        "📢 APRENDE: 'BE QUIET' significa 'Silencio / Cállate'. ¡Repítelo!",
        "Be quiet.",
        "Silencio.",
        "Beginner"
    ),
    SpokenPhrase(
        "📢 APRENDE: 'LISTEN TO ME' significa 'Escúchame'. ¡Repítelo!",
        "Listen to me.",
        "Escúchame.",
        "Beginner"
    ),
    SpokenPhrase(
        "📢 APRENDE: 'LOOK AT THE BOARD' significa 'Mira el pizarrón'. ¡Repítelo!",
        "Look at the board.",
        "Mira el pizarrón.",
        "Beginner"
    ),
    SpokenPhrase(
        "📢 APRENDE: 'RAISE YOUR HAND' significa 'Levanta la mano'. ¡Repítelo!",
        "Raise your hand.",
        "Levanta la mano.",
        "Beginner"
    ),
    SpokenPhrase(
        "📢 APRENDE: 'LINE UP' significa 'Haz una fila'. ¡Repítelo!",
        "Line up.",
        "Haz una fila.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 Tu maestra te dice 'Open your book'. ¿Qué haces?",
        "I open my book.",
        "Abro mi libro.",
        "Beginner"
    ),

    // ════════════════════════════════════════════════════════════════════════
    //  BLOQUE 28 — OPUESTOS / CONTRARIOS 🔄
    // ════════════════════════════════════════════════════════════════════════

    SpokenPhrase(
        "🔄 APRENDE: BIG (grande) ↔ SMALL (pequeño). ¡Repítelos!",
        "Big. Small.",
        "Grande. Pequeño.",
        "Beginner"
    ),
    SpokenPhrase(
        "🔄 APRENDE: TALL (alto) ↔ SHORT (bajo/corto). ¡Repítelos!",
        "Tall. Short.",
        "Alto. Bajo.",
        "Beginner"
    ),
    SpokenPhrase(
        "🔄 APRENDE: FAST (rápido) ↔ SLOW (lento). ¡Repítelos!",
        "Fast. Slow.",
        "Rápido. Lento.",
        "Beginner"
    ),
    SpokenPhrase(
        "🔄 APRENDE: OLD (viejo) ↔ NEW (nuevo). ¡Repítelos!",
        "Old. New.",
        "Viejo. Nuevo.",
        "Beginner"
    ),
    SpokenPhrase(
        "🔄 APRENDE: CLEAN (limpio) ↔ DIRTY (sucio). ¡Repítelos!",
        "Clean. Dirty.",
        "Limpio. Sucio.",
        "Beginner"
    ),
    SpokenPhrase(
        "🔄 APRENDE: EASY (fácil) ↔ DIFFICULT / HARD (difícil). ¡Repítelos!",
        "Easy. Difficult. Hard.",
        "Fácil. Difícil.",
        "Beginner"
    ),
    SpokenPhrase(
        "🔄 APRENDE: OPEN (abierto) ↔ CLOSED (cerrado). ¡Repítelos!",
        "Open. Closed.",
        "Abierto. Cerrado.",
        "Beginner"
    ),
    SpokenPhrase(
        "🔄 APRENDE: UP (arriba) ↔ DOWN (abajo). ¡Repítelos!",
        "Up. Down.",
        "Arriba. Abajo.",
        "Beginner"
    ),
    SpokenPhrase(
        "🔄 APRENDE: LEFT (izquierda) ↔ RIGHT (derecha). ¡Repítelos!",
        "Left. Right.",
        "Izquierda. Derecha.",
        "Beginner"
    ),
    SpokenPhrase(
        "🔄 APRENDE: IN (dentro) ↔ OUT (fuera). ¡Repítelos!",
        "In. Out.",
        "Dentro. Fuera.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 REPASO OPUESTOS: ¿Cuál es el opuesto de BIG (grande)?",
        "Small.",
        "Pequeño.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 ¿Cuál es el opuesto de FAST (rápido)?",
        "Slow.",
        "Lento.",
        "Beginner"
    ),

    // ════════════════════════════════════════════════════════════════════════
    //  BLOQUE 29 — DEPORTES Y ACTIVIDADES ⚽
    // ════════════════════════════════════════════════════════════════════════

    SpokenPhrase(
        "⚽ APRENDE: 'Fútbol' en inglés es → FOOTBALL o SOCCER.",
        "Football. Soccer.",
        "Fútbol.",
        "Beginner"
    ),
    SpokenPhrase(
        "🏀 APRENDE: 'Baloncesto / Básquetbol' en inglés es → BASKETBALL.",
        "Basketball.",
        "Baloncesto.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎾 APRENDE: 'Tenis' en inglés es → TENNIS.",
        "Tennis.",
        "Tenis.",
        "Beginner"
    ),
    SpokenPhrase(
        "🏊 APRENDE: 'Nadar' en inglés es → SWIM. Me gusta nadar → I LIKE TO SWIM.",
        "Swim. I like to swim.",
        "Nadar. Me gusta nadar.",
        "Beginner"
    ),
    SpokenPhrase(
        "🚴 APRENDE: 'Montar en bici' en inglés es → RIDE A BIKE.",
        "Ride a bike.",
        "Montar en bici.",
        "Beginner"
    ),
    SpokenPhrase(
        "💃 APRENDE: 'Bailar' en inglés es → DANCE. Me gusta bailar → I LIKE TO DANCE.",
        "Dance. I like to dance.",
        "Bailar. Me gusta bailar.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎵 APRENDE: 'Cantar' en inglés es → SING. Me gusta cantar → I LIKE TO SING.",
        "Sing. I like to sing.",
        "Cantar. Me gusta cantar.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎨 APRENDE: 'Pintar' en inglés es → PAINT. Me gusta pintar → I LIKE TO PAINT.",
        "Paint. I like to paint.",
        "Pintar. Me gusta pintar.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 REPASO DEPORTES: ¿Cuál es tu deporte favorito? Di: 'My favourite sport is' y el deporte.",
        "My favourite sport is",
        "Mi deporte favorito es ___.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 ¿Sabes nadar? Di en inglés: 'I can swim'.",
        "I can swim.",
        "Puedo nadar / Sé nadar.",
        "Beginner"
    ),

    // ════════════════════════════════════════════════════════════════════════
    //  BLOQUE 30 — LA NATURALEZA 🌿
    // ════════════════════════════════════════════════════════════════════════

    SpokenPhrase(
        "🌳 APRENDE: 'Árbol' en inglés es → TREE.",
        "Tree.",
        "Árbol.",
        "Beginner"
    ),
    SpokenPhrase(
        "🌸 APRENDE: 'Flor' en inglés es → FLOWER.",
        "Flower.",
        "Flor.",
        "Beginner"
    ),
    SpokenPhrase(
        "🌿 APRENDE: 'Hierba / Pasto' en inglés es → GRASS.",
        "Grass.",
        "Hierba / Pasto.",
        "Beginner"
    ),
    SpokenPhrase(
        "🌊 APRENDE: 'Río' en inglés es → RIVER. 'Mar / Océano' es → SEA / OCEAN.",
        "River. Sea. Ocean.",
        "Río. Mar. Océano.",
        "Beginner"
    ),
    SpokenPhrase(
        "☀️ APRENDE: 'Sol' en inglés es → SUN.",
        "Sun.",
        "Sol.",
        "Beginner"
    ),
    SpokenPhrase(
        "🌙 APRENDE: 'Luna' en inglés es → MOON.",
        "Moon.",
        "Luna.",
        "Beginner"
    ),
    SpokenPhrase(
        "⭐ APRENDE: 'Estrella' en inglés es → STAR.",
        "Star.",
        "Estrella.",
        "Beginner"
    ),
    SpokenPhrase(
        "☁️ APRENDE: 'Nube' en inglés es → CLOUD.",
        "Cloud.",
        "Nube.",
        "Beginner"
    ),
    SpokenPhrase(
        "⛰️ APRENDE: 'Montaña' en inglés es → MOUNTAIN. 'Volcán' es → VOLCANO.",
        "Mountain. Volcano.",
        "Montaña. Volcán.",
        "Beginner"
    ),
    SpokenPhrase(
        "🌵 APRENDE: 'Desierto' en inglés es → DESERT.",
        "Desert.",
        "Desierto.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 REPASO NATURALEZA: ¿Cómo se dice 'Me gustan las flores' en inglés?",
        "I like flowers.",
        "Me gustan las flores.",
        "Beginner"
    ),

    // ════════════════════════════════════════════════════════════════════════
    //  BLOQUE 31 — HABITACIONES DE LA CASA 🏠
    // ════════════════════════════════════════════════════════════════════════

    SpokenPhrase(
        "🛋️ APRENDE: 'Sala / Salón' en inglés es → LIVING ROOM.",
        "Living room.",
        "Sala / Salón.",
        "Beginner"
    ),
    SpokenPhrase(
        "🍳 APRENDE: 'Cocina' en inglés es → KITCHEN.",
        "Kitchen.",
        "Cocina.",
        "Beginner"
    ),
    SpokenPhrase(
        "🛏️ APRENDE: 'Habitación / Cuarto' en inglés es → BEDROOM.",
        "Bedroom.",
        "Habitación / Cuarto.",
        "Beginner"
    ),
    SpokenPhrase(
        "🚿 APRENDE: 'Baño' en inglés es → BATHROOM.",
        "Bathroom.",
        "Baño.",
        "Beginner"
    ),
    SpokenPhrase(
        "🪴 APRENDE: 'Jardín' en inglés es → GARDEN.",
        "Garden.",
        "Jardín.",
        "Beginner"
    ),
    SpokenPhrase(
        "🚪 APRENDE: 'Puerta' en inglés es → DOOR. 'Ventana' es → WINDOW.",
        "Door. Window.",
        "Puerta. Ventana.",
        "Beginner"
    ),
    SpokenPhrase(
        "🪜 APRENDE: 'Escaleras' en inglés es → STAIRS.",
        "Stairs.",
        "Escaleras.",
        "Beginner"
    ),
    SpokenPhrase(
        "🛋️ APRENDE: 'Sofá' en inglés es → SOFA o COUCH.",
        "Sofa. Couch.",
        "Sofá.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 REPASO CASA: ¿En qué habitación comes? Di: 'I eat in the kitchen'.",
        "I eat in the kitchen.",
        "Como en la cocina.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 ¿En qué habitación duermes? Di: 'I sleep in the bedroom'.",
        "I sleep in the bedroom.",
        "Duermo en la habitación.",
        "Beginner"
    ),

    // ════════════════════════════════════════════════════════════════════════
    //  BLOQUE 32 — PROFESIONES 👩‍⚕️
    // ════════════════════════════════════════════════════════════════════════

    SpokenPhrase(
        "👩‍🏫 APRENDE: 'Maestro/a' en inglés es → TEACHER.",
        "Teacher.",
        "Maestro/a.",
        "Beginner"
    ),
    SpokenPhrase(
        "👨‍⚕️ APRENDE: 'Médico/a' en inglés es → DOCTOR.",
        "Doctor.",
        "Médico/a.",
        "Beginner"
    ),
    SpokenPhrase(
        "👮 APRENDE: 'Policía' en inglés es → POLICE OFFICER.",
        "Police officer.",
        "Policía.",
        "Beginner"
    ),
    SpokenPhrase(
        "🚒 APRENDE: 'Bombero/a' en inglés es → FIREFIGHTER.",
        "Firefighter.",
        "Bombero/a.",
        "Beginner"
    ),
    SpokenPhrase(
        "👨‍🍳 APRENDE: 'Cocinero/a' en inglés es → COOK o CHEF.",
        "Cook. Chef.",
        "Cocinero/a.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎨 APRENDE: 'Artista / Pintor' en inglés es → ARTIST.",
        "Artist.",
        "Artista.",
        "Beginner"
    ),
    SpokenPhrase(
        "👨‍🌾 APRENDE: 'Agricultor / Granjero' en inglés es → FARMER.",
        "Farmer.",
        "Agricultor / Granjero.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 REPASO PROFESIONES: ¿Qué quieres ser de grande? Di: 'I want to be a' y la profesión.",
        "I want to be a",
        "Quiero ser un/una ___.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 ¿Qué trabajo hace tu mamá o tu papá? Di: 'My mum is a' o 'My dad is a' y la profesión.",
        "My mum is a",
        "Mi mamá es ___.",
        "Beginner"
    ),

    // ════════════════════════════════════════════════════════════════════════
    //  BLOQUE 33 — PUEDO / NO PUEDO (CAN / CAN'T) 💪
    // ════════════════════════════════════════════════════════════════════════

    SpokenPhrase(
        "💪 APRENDE: Para decir que PUEDES algo → I CAN. Ejemplo: I CAN RUN = Puedo correr.",
        "I can run.",
        "Puedo correr.",
        "Beginner"
    ),
    SpokenPhrase(
        "🚫 APRENDE: Para decir que NO PUEDES algo → I CANNOT o I CAN'T. Ejemplo: I CAN'T FLY.",
        "I can't fly.",
        "No puedo volar.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 ¿Puedes nadar? Di en inglés: 'I can swim'.",
        "I can swim.",
        "Puedo nadar.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 ¿Puedes volar como un pájaro? Responde en inglés.",
        "I can't fly.",
        "No puedo volar.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 ¿Puedes leer en inglés? Di: 'I can read'.",
        "I can read.",
        "Puedo leer.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 ¿Sabes montar en bicicleta? Di: 'I can ride a bike'.",
        "I can ride a bike.",
        "Puedo montar en bicicleta.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 ¿Sabes cantar? Di: 'I can sing'.",
        "I can sing.",
        "Puedo cantar.",
        "Beginner"
    ),
    SpokenPhrase(
        "❓ APRENDE: Para preguntar si alguien puede hacer algo → CAN YOU ___? Ejemplo: CAN YOU JUMP?",
        "Can you jump?",
        "¿Puedes saltar?",
        "Beginner"
    ),

    // ════════════════════════════════════════════════════════════════════════
    //  BLOQUE 34 — HAY UN / HAY UNOS (THERE IS / THERE ARE) 🔍
    // ════════════════════════════════════════════════════════════════════════

    SpokenPhrase(
        "🔍 APRENDE: Para decir 'Hay un/una' → THERE IS. Ejemplo: THERE IS A CAT = Hay un gato.",
        "There is a cat.",
        "Hay un gato.",
        "Beginner"
    ),
    SpokenPhrase(
        "🔍 APRENDE: Para decir 'Hay varios' → THERE ARE. Ejemplo: THERE ARE BOOKS = Hay libros.",
        "There are books.",
        "Hay libros.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 Di en inglés: 'Hay un perro en el parque'.",
        "There is a dog in the park.",
        "Hay un perro en el parque.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 Di en inglés: 'Hay tres niños en clase'.",
        "There are three children in the class.",
        "Hay tres niños en clase.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 ¿Cuántas sillas hay en tu clase? Di: 'There are' + número + 'chairs in my class'.",
        "There are chairs in my class",
        "Hay ___ sillas en mi clase.",
        "Beginner"
    ),

    // ════════════════════════════════════════════════════════════════════════
    //  BLOQUE 35 — RUTINA DIARIA 🌅
    // ════════════════════════════════════════════════════════════════════════

    SpokenPhrase(
        "🌅 APRENDE: 'Levantarse' en inglés es → WAKE UP o GET UP.",
        "I wake up at seven o'clock.",
        "Me levanto a las siete en punto.",
        "Beginner"
    ),
    SpokenPhrase(
        "🪥 APRENDE: 'Cepillarse los dientes' en inglés es → BRUSH MY TEETH.",
        "I brush my teeth.",
        "Me cepillo los dientes.",
        "Beginner"
    ),
    SpokenPhrase(
        "🚿 APRENDE: 'Bañarse / Ducharse' en inglés es → TAKE A SHOWER.",
        "I take a shower.",
        "Me ducho.",
        "Beginner"
    ),
    SpokenPhrase(
        "🍳 APRENDE: 'Desayunar' en inglés es → HAVE BREAKFAST.",
        "I have breakfast.",
        "Desayuno.",
        "Beginner"
    ),
    SpokenPhrase(
        "🏫 APRENDE: 'Ir a la escuela' en inglés es → GO TO SCHOOL.",
        "I go to school.",
        "Voy a la escuela.",
        "Beginner"
    ),
    SpokenPhrase(
        "🍽️ APRENDE: 'Almorzar' en inglés es → HAVE LUNCH.",
        "I have lunch.",
        "Almuerzo.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎮 APRENDE: 'Jugar después de clase' → I PLAY AFTER SCHOOL.",
        "I play after school.",
        "Juego después de la escuela.",
        "Beginner"
    ),
    SpokenPhrase(
        "📖 APRENDE: 'Hacer la tarea' en inglés es → DO MY HOMEWORK.",
        "I do my homework.",
        "Hago mi tarea.",
        "Beginner"
    ),
    SpokenPhrase(
        "🍽️ APRENDE: 'Cenar' en inglés es → HAVE DINNER.",
        "I have dinner.",
        "Ceno.",
        "Beginner"
    ),
    SpokenPhrase(
        "🛏️ APRENDE: 'Irse a dormir' en inglés es → GO TO BED.",
        "I go to bed.",
        "Me voy a dormir.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 REPASO RUTINA: ¿Qué haces por la mañana primero? Di: 'First, I wake up'.",
        "First, I wake up.",
        "Primero, me levanto.",
        "Beginner"
    ),
    SpokenPhrase(
        "🎤 Di tu rutina completa en inglés: 'I wake up, I brush my teeth, I have breakfast and I go to school'.",
        "I wake up, I brush my teeth, I have breakfast and I go to school.",
        "Me levanto, me cepillo los dientes, desayuno y voy a la escuela.",
        "Beginner"
    ),

    // ════════════════════════════════════════════════════════════════════════
    //  BLOQUE 36 — GRAN REPASO FINAL 🏆
    // ════════════════════════════════════════════════════════════════════════

    SpokenPhrase(
        "🏆 REPASO: Di un saludo, tu nombre, tu edad y de dónde eres en inglés.",
        "Hello! My name is. I am years old. I am from.",
        "¡Hola! Me llamo ___. Tengo ___ años. Soy de ___.",
        "Beginner"
    ),
    SpokenPhrase(
        "🏆 REPASO: Di tres cosas que te gustan en inglés.",
        "I like. I like. I like.",
        "Me gusta ___. Me gusta ___. Me gusta ___.",
        "Beginner"
    ),
    SpokenPhrase(
        "🏆 REPASO: Describe el clima de hoy y cómo te sientes.",
        "Today it is. I am.",
        "Hoy está ___. Estoy ___.",
        "Beginner"
    ),
    SpokenPhrase(
        "🏆 REPASO: Di lo que puedes hacer.",
        "I can run. I can swim. I can read.",
        "Puedo correr. Puedo nadar. Puedo leer.",
        "Beginner"
    ),
    SpokenPhrase(
        "🏆 REPASO FINAL: ¡Felicidades! Di en inglés '¡Lo logré! ¡Soy increíble!'",
        "I did it! I am amazing!",
        "¡Lo logré! ¡Soy increíble!",
        "Beginner"
    )
)