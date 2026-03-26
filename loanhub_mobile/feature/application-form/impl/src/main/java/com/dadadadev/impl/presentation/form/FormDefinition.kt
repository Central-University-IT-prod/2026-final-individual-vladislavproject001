package com.dadadadev.impl.presentation.form

import com.dadadadev.domain.model.ApplicationType
import com.dadadadev.impl.presentation.form.pages.autoLoanPages
import com.dadadadev.impl.presentation.form.pages.consumerCreditPages
import com.dadadadev.impl.presentation.form.pages.creditCardPages
import com.dadadadev.impl.presentation.form.pages.leasingPages
import com.dadadadev.impl.presentation.form.pages.mortgagePages

object FormDefinition {
    fun pages(applicationType: ApplicationType): List<FormPage> = when (applicationType) {
        ApplicationType.CONSUMER_CREDIT -> consumerCreditPages()
        ApplicationType.CREDIT_CARD -> creditCardPages()
        ApplicationType.MORTGAGE -> mortgagePages()
        ApplicationType.AUTO_LOAN -> autoLoanPages()
        ApplicationType.LEASING -> leasingPages()
    }
}
