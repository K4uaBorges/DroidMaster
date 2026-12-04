package view.theme

import androidx.compose.ui.graphics.Color

data class DroidMasterColors(

//  GENERAL APP COLORS
    val primaryColor: Color,
    val secondaryColor: Color,
    val tertiaryColor: Color,
    val backgroundColor: Color,
    val textColor: Color,

//  USER COLORS
    val userBubbleColor: Color,
    val userTextColor: Color,

//  TIME COLORS
    val timeTextColor: Color,
    val timeBubbleColor: Color,

//  INPUT RELATED COLORS
    val bubbleColor: Color,
    val inputTextColor: Color,
    val placeholderColor: Color,
    val buttonColor: Color,
    val disabledButtonColor: Color,
    val iconColor: Color,
    val disabledIconColor: Color,
)


object DroidMasterPalettes {

    val main = DroidMasterColors(
        primaryColor = Color(0xFFFF7A59),
        secondaryColor = Color(0xFFFFE6DC),
        tertiaryColor = Color(0xFFA84F35),
        backgroundColor = Color.White,
        textColor = Color.Black,

        userBubbleColor = Color(0xFFFF7A59),
        userTextColor = Color.White,

        timeBubbleColor = Color(0xFFFFE6DC),
        timeTextColor = Color(0xFFA84F35),

        bubbleColor = Color(0xFFFFE6DC),
        inputTextColor = Color.Black,
        placeholderColor = Color(0xFF8F7D76),
        buttonColor = Color(0xFFFF7A59),
        disabledButtonColor = Color(0xFFFFE6DC),
        iconColor = Color.White,
        disabledIconColor = Color(0xFFA84F35)
    )

    val ocean = DroidMasterColors(
        primaryColor = Color(0xFF1976D2),
        secondaryColor = Color(0xFFE3F2FD),
        tertiaryColor = Color(0xFF0D47A1),
        backgroundColor = Color.White,
        textColor = Color.Black,

        userBubbleColor = Color(0xFF1976D2),
        userTextColor = Color.White,

        timeBubbleColor = Color(0xFFE3F2FD),
        timeTextColor = Color(0xFF0D47A1),

        bubbleColor = Color(0xFFE3F2FD),
        inputTextColor = Color.Black,
        placeholderColor = Color(0xFF8F7D76),
        buttonColor = Color(0xFF1976D2),
        disabledButtonColor = Color(0xFFE3F2FD),
        iconColor = Color.White,
        disabledIconColor = Color(0xFF0D47A1)
    )

    val forest = DroidMasterColors(
        primaryColor = Color(0xFF1E7900),
        secondaryColor = Color(0xFFE6F4E7),
        tertiaryColor = Color(0xFF1B5E20),
        backgroundColor = Color.White,
        textColor = Color.Black,

        userBubbleColor = Color(0xFF1E7900),
        userTextColor = Color.White,

        timeBubbleColor = Color(0xFFE6F4E7),
        timeTextColor = Color(0xFF1B5E20),

        bubbleColor = Color(0xFFE6F4E7),
        inputTextColor = Color.Black,
        placeholderColor = Color(0xFF8F7D76),
        buttonColor = Color(0xFF1E7900),
        disabledButtonColor = Color(0xFFE6F4E7),
        iconColor = Color.White,
        disabledIconColor = Color(0xFF1B5E20)
    )

    val dark = DroidMasterColors(
        primaryColor = Color(0xFF343434),
        secondaryColor = Color(0xFFA84F35),
        tertiaryColor = Color(0xFFFFE6DC),
        backgroundColor = Color(0xFF262726),
        textColor = Color.White,

        userBubbleColor = Color(0xFFFFE6DC),
        userTextColor = Color.Black,

        timeBubbleColor = Color(0xFFA84F35),
        timeTextColor = Color(0xFFFFE6DC),

        bubbleColor = Color(0xFFA84F35),
        inputTextColor = Color.White,
        placeholderColor = Color(0xffebebeb),
        buttonColor = Color(0xFFFFE6DC),
        disabledButtonColor = Color(0xFFA84F35),
        iconColor = Color(0xFFA84F35),
        disabledIconColor = Color(0xFFFFE6DC)
    )

}




//    val Primary = Color(0xFFFF7A59),
//    val Secundary = Color(0xFFFFE6DC),
//    val Tertiary = Color(0xFFA84F35)
//    val Quaternary = Color.White
//
//    val UserBubbleColor = Color(0xFFFF7A59)
//    val TextColor = Color.White
//    val TimeTextColor = Color(0xFFA84F35)
//    val TimeBubbleColor = Color(0xFFFFE6DC)
//
//    val InputBubbleColor = Color(0xFFFFE6DC)
//    val InputTextColor = Color.Black
//    val InputPlaceholderColor = Color(0xFF8F7D76)
//    val SendButtonColor = Color(0xFFFF7A59)                     // Color(0xFFA84F35)
//    val SendIconColor = Color.White
//    val DisabledSendIconColor = Color.Black
//    val DisabledSendButtonColor = Color.Transparent
