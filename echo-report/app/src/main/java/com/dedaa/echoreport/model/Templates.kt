package com.dedaa.echoreport.model

data class SectionDef(
    val key: String,
    val title: String,
    val arabicTitle: String,
    val normalText: String,
    val quickPhrases: List<String>,
)

/**
 * The fixed "normal study" wording. Every section starts from [normalText] and the
 * operator edits only what the study actually showed.
 */
object Templates {

    const val NORMAL_CONCLUSION = "Normal transthoracic echocardiographic study."

    val conclusionPhrases = listOf(
        "Normal chamber dimensions with preserved LV systolic function.",
        "Preserved LV systolic function (EF within normal limits).",
        "Mildly impaired LV systolic function.",
        "Moderately impaired LV systolic function.",
        "Severely impaired LV systolic function.",
        "LV hypertrophy consistent with hypertensive heart disease.",
        "Regional wall motion abnormality suggestive of ischaemic heart disease.",
        "Rheumatic valvular heart disease.",
        "Pulmonary hypertension.",
        "No echocardiographic evidence of pulmonary hypertension.",
        "No intracardiac shunt detected.",
        "No pericardial effusion.",
    )

    val recommendationPhrases = listOf(
        "Clinical correlation is recommended.",
        "Follow-up echocardiography in 6 months.",
        "Follow-up echocardiography in 12 months.",
        "Transoesophageal echocardiography is recommended for further assessment.",
        "Cardiology consultation is recommended.",
        "Blood pressure control is advised.",
        "Suboptimal acoustic window; images of limited quality.",
    )

    val rhythmOptions = listOf(
        "Sinus rhythm",
        "Sinus tachycardia",
        "Sinus bradycardia",
        "Atrial fibrillation",
        "Atrial flutter",
        "Paced rhythm",
    )

    val indicationPhrases = listOf(
        "Chest pain",
        "Dyspnoea",
        "Palpitations",
        "Hypertension",
        "Diabetes mellitus",
        "Heart murmur",
        "Syncope",
        "Pre-operative assessment",
        "Follow-up study",
        "Rheumatic fever follow-up",
        "Suspected heart failure",
        "Lower limb oedema",
    )

    val sections: List<SectionDef> = listOf(
        SectionDef(
            key = "lv",
            title = "Left Ventricle",
            arabicTitle = "البطين الأيسر",
            normalText = "Normal left ventricular cavity dimensions with normal wall thickness. " +
                "Normal global and regional systolic function; no regional wall motion abnormality. " +
                "Normal left ventricular diastolic filling pattern.",
            quickPhrases = listOf(
                "Mild concentric left ventricular hypertrophy.",
                "Moderate concentric left ventricular hypertrophy.",
                "Severe concentric left ventricular hypertrophy.",
                "Eccentric left ventricular hypertrophy.",
                "Dilated left ventricular cavity.",
                "Mildly impaired global systolic function.",
                "Moderately impaired global systolic function.",
                "Severely impaired global systolic function.",
                "Global hypokinesia.",
                "Hypokinesia of the anterior wall.",
                "Hypokinesia of the inferior wall.",
                "Hypokinesia of the interventricular septum.",
                "Hypokinesia of the lateral wall.",
                "Akinesia of the apex.",
                "Apical aneurysm.",
                "Apical mural thrombus.",
                "Grade I diastolic dysfunction (impaired relaxation).",
                "Grade II diastolic dysfunction (pseudonormal filling).",
                "Grade III diastolic dysfunction (restrictive filling).",
            ),
        ),
        SectionDef(
            key = "rv",
            title = "Right Ventricle",
            arabicTitle = "البطين الأيمن",
            normalText = "Normal right ventricular size and systolic function.",
            quickPhrases = listOf(
                "Mildly dilated right ventricle.",
                "Moderately dilated right ventricle.",
                "Severely dilated right ventricle.",
                "Impaired right ventricular systolic function.",
                "Right ventricular hypertrophy.",
                "Right ventricular pressure overload pattern.",
                "Right ventricular volume overload pattern.",
                "Paradoxical septal motion.",
            ),
        ),
        SectionDef(
            key = "atria",
            title = "Atria",
            arabicTitle = "الأذينان",
            normalText = "Normal left and right atrial dimensions. No intracavitary mass or thrombus seen.",
            quickPhrases = listOf(
                "Mildly dilated left atrium.",
                "Moderately dilated left atrium.",
                "Severely dilated left atrium.",
                "Dilated right atrium.",
                "Biatrial enlargement.",
                "Spontaneous echo contrast in the left atrium.",
            ),
        ),
        SectionDef(
            key = "mv",
            title = "Mitral Valve",
            arabicTitle = "الصمام التاجي",
            normalText = "Structurally normal mitral valve with normal leaflet mobility. " +
                "No mitral stenosis. No mitral regurgitation.",
            quickPhrases = listOf(
                "Trivial mitral regurgitation.",
                "Mild mitral regurgitation.",
                "Moderate mitral regurgitation.",
                "Severe mitral regurgitation.",
                "Mitral valve prolapse.",
                "Rheumatic mitral valve disease with thickened leaflets.",
                "Mild mitral stenosis.",
                "Moderate mitral stenosis.",
                "Severe mitral stenosis.",
                "Mitral annular calcification.",
                "Normally functioning mitral valve prosthesis.",
            ),
        ),
        SectionDef(
            key = "av",
            title = "Aortic Valve",
            arabicTitle = "الصمام الأبهري",
            normalText = "Trileaflet aortic valve with normal cusp separation. " +
                "No aortic stenosis. No aortic regurgitation.",
            quickPhrases = listOf(
                "Trivial aortic regurgitation.",
                "Mild aortic regurgitation.",
                "Moderate aortic regurgitation.",
                "Severe aortic regurgitation.",
                "Aortic valve sclerosis without significant stenosis.",
                "Mild aortic stenosis.",
                "Moderate aortic stenosis.",
                "Severe aortic stenosis.",
                "Bicuspid aortic valve.",
                "Normally functioning aortic valve prosthesis.",
            ),
        ),
        SectionDef(
            key = "tv",
            title = "Tricuspid Valve",
            arabicTitle = "الصمام ثلاثي الشرف",
            normalText = "Structurally normal tricuspid valve. Trivial tricuspid regurgitation. " +
                "Estimated pulmonary artery systolic pressure within normal limits.",
            quickPhrases = listOf(
                "Mild tricuspid regurgitation.",
                "Moderate tricuspid regurgitation.",
                "Severe tricuspid regurgitation.",
                "Mild pulmonary hypertension.",
                "Moderate pulmonary hypertension.",
                "Severe pulmonary hypertension.",
                "Tricuspid regurgitation jet inadequate for pressure estimation.",
            ),
        ),
        SectionDef(
            key = "pv",
            title = "Pulmonary Valve",
            arabicTitle = "الصمام الرئوي",
            normalText = "Structurally normal pulmonary valve. No stenosis and no significant regurgitation.",
            quickPhrases = listOf(
                "Trivial pulmonary regurgitation.",
                "Mild pulmonary regurgitation.",
                "Mild pulmonary stenosis.",
                "Moderate pulmonary stenosis.",
                "Dilated main pulmonary artery.",
            ),
        ),
        SectionDef(
            key = "aorta",
            title = "Aorta",
            arabicTitle = "الأبهر",
            normalText = "Normal aortic root, sinuses of Valsalva and ascending aorta. " +
                "No evidence of coarctation.",
            quickPhrases = listOf(
                "Dilated aortic root.",
                "Dilated ascending aorta.",
                "Sclerotic aortic walls.",
                "Coarctation of the aorta.",
            ),
        ),
        SectionDef(
            key = "septa",
            title = "Interatrial / Interventricular Septum",
            arabicTitle = "الحاجز بين الأذينين والبطينين",
            normalText = "Intact interatrial and interventricular septa. " +
                "No shunt detected on colour Doppler interrogation.",
            quickPhrases = listOf(
                "Secundum atrial septal defect with left-to-right shunt.",
                "Patent foramen ovale.",
                "Perimembranous ventricular septal defect with left-to-right shunt.",
                "Muscular ventricular septal defect.",
                "Aneurysmal interatrial septum.",
            ),
        ),
        SectionDef(
            key = "pericardium",
            title = "Pericardium",
            arabicTitle = "التامور",
            normalText = "No pericardial effusion. Normal pericardial appearance.",
            quickPhrases = listOf(
                "Trivial pericardial effusion.",
                "Small pericardial effusion.",
                "Moderate pericardial effusion.",
                "Large pericardial effusion.",
                "No echocardiographic evidence of cardiac tamponade.",
                "Echocardiographic features suggestive of cardiac tamponade.",
                "Thickened pericardium.",
            ),
        ),
        SectionDef(
            key = "ivc",
            title = "Inferior Vena Cava",
            arabicTitle = "الوريد الأجوف السفلي",
            normalText = "Inferior vena cava of normal calibre with more than 50% inspiratory collapse " +
                "(estimated right atrial pressure 3 mmHg).",
            quickPhrases = listOf(
                "Dilated IVC with more than 50% collapse (estimated RA pressure 8 mmHg).",
                "Dilated IVC with less than 50% collapse (estimated RA pressure 15 mmHg).",
                "IVC not adequately visualised.",
            ),
        ),
    )

    fun def(key: String): SectionDef? = sections.firstOrNull { it.key == key }
}
