package view.title

import androidx.annotation.StringRes

import DroidMaster.apps.R

import androidx.compose.ui.res.stringResource

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import view.theme.LocalDroidMasterTheme

data class SuggestedTopic(
    @StringRes val title: Int,
    @StringRes val prompt: Int
)

private object SuggestedTopics {
    val list = listOf(
        SuggestedTopic(
            R.string.topic_kotlin,
            R.string.prompt_kotlin
        ),
        SuggestedTopic(
            R.string.topic_projects,
            R.string.prompt_projects
        ),
        SuggestedTopic(
            R.string.topic_explain,
            R.string.prompt_explain
        ),
        SuggestedTopic(
            R.string.topic_organize,
            R.string.prompt_organize
        ),
        SuggestedTopic(
            R.string.topic_summarize_email,
            R.string.prompt_summarize_email
        ),
        SuggestedTopic(
            R.string.topic_write_text,
            R.string.prompt_write_text
        ),
        SuggestedTopic(
            R.string.topic_study_plan,
            R.string.prompt_study_plan
        ),
        SuggestedTopic(
            R.string.topic_code,
            R.string.prompt_code
        ),
        SuggestedTopic(
            R.string.topic_python,
            R.string.prompt_python
        ),
        SuggestedTopic(
            R.string.topic_java,
            R.string.prompt_java
        ),
        SuggestedTopic(
            R.string.topic_sql,
            R.string.prompt_sql
        ),
        SuggestedTopic(
            R.string.topic_web,
            R.string.prompt_web
        ),
        SuggestedTopic(
            R.string.topic_git,
            R.string.prompt_git
        ),
        SuggestedTopic(
            R.string.topic_algorithms,
            R.string.prompt_algorithms
        ),
        SuggestedTopic(
            R.string.topic_quiz,
            R.string.prompt_quiz
        ),
        SuggestedTopic(
            R.string.topic_checklist,
            R.string.prompt_checklist
        ),
        SuggestedTopic(
            R.string.topic_email,
            R.string.prompt_email
        )
    )

    fun random(): List<SuggestedTopic> {
        return list.shuffled().take(4)
    }
}

@Composable
fun SuggestedTopicsView(
    onSuggestedTopicClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = LocalDroidMasterTheme.current

    val topics = remember {
        SuggestedTopics.random()
    }

    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        maxItemsInEachRow = 2
    ) {
        topics.forEach { topic ->
            val prompt = stringResource(topic.prompt)

            Surface(
                onClick = {
                    onSuggestedTopicClick(prompt)
                },
                modifier = Modifier
                    .weight(1f)
                    .height(76.dp),
                shape = RoundedCornerShape(18.dp),
                color = theme.colors.bubbleColor,
                shadowElevation = 8.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(topic.title),
                        color = theme.colors.tertiaryColor,
                        fontSize = 18.sp,
                        maxLines = 2,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
