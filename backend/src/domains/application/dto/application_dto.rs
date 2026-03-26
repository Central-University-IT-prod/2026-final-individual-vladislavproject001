use serde::{Deserialize, Serialize};
use utoipa::ToSchema;

pub type ApplicationId = String;
pub type InstantIso8601 = String;
pub type LocalDateIso = String;

#[derive(Debug, Clone, Serialize, Deserialize, ToSchema)]
#[serde(rename_all = "camelCase")]
pub struct ApplicationDto {
    pub id: ApplicationId,
    #[serde(rename = "type")]
    pub app_type: ApplicationTypeDto,
    pub status: ApplicationStatusDto,
    pub created_at: InstantIso8601,
    pub payload: ApplicationPayloadDto,
}

#[derive(Debug, Clone, Serialize, Deserialize, ToSchema, PartialEq, Eq)]
#[serde(rename_all = "SCREAMING_SNAKE_CASE")]
pub enum ApplicationTypeDto {
    ConsumerCredit,
    CreditCard,
    Mortgage,
    AutoLoan,
}

#[derive(Debug, Clone, Serialize, Deserialize, ToSchema, PartialEq, Eq)]
#[serde(rename_all = "SCREAMING_SNAKE_CASE")]
pub enum ApplicationStatusDto {
    Submitted,
    Approved,
}

#[derive(Debug, Clone, Serialize, Deserialize, ToSchema)]
#[serde(rename_all = "camelCase")]
pub struct MoneyDto {
    pub amount: String,
    pub currency: CurrencyDto,
}

#[derive(Debug, Clone, Serialize, Deserialize, ToSchema)]
#[serde(rename_all = "SCREAMING_SNAKE_CASE")]
pub enum CurrencyDto {
    Rub,
    Usd,
    Eur,
    Cny,
    Usdt,
}

#[derive(Debug, Clone, Serialize, Deserialize, ToSchema)]
#[serde(rename_all = "camelCase")]
pub struct ApplicantDto {
    pub name: PersonNameDto,
    #[serde(default)]
    pub birth_date: Option<LocalDateIso>,
    pub contacts: ContactsDto,
    pub documents: DocumentsDto,
    #[serde(default)]
    pub registration_address: Option<PostalAddressDto>,
    #[serde(default)]
    pub residence_address: Option<PostalAddressDto>,
}

#[derive(Debug, Clone, Serialize, Deserialize, ToSchema)]
#[serde(rename_all = "camelCase")]
pub struct PersonNameDto {
    pub last_name: String,
    pub first_name: String,
    #[serde(default)]
    pub middle_name: Option<String>,
}

#[derive(Debug, Clone, Serialize, Deserialize, ToSchema)]
#[serde(rename_all = "camelCase")]
pub struct ContactsDto {
    pub phone: String,
    #[serde(default)]
    pub email: Option<String>,
}

#[derive(Debug, Clone, Serialize, Deserialize, ToSchema)]
#[serde(rename_all = "camelCase")]
pub struct DocumentsDto {
    pub passport: PassportDto,
    #[serde(default)]
    pub inn: Option<String>,
    #[serde(default)]
    pub snils: Option<String>,
}

#[derive(Debug, Clone, Serialize, Deserialize, ToSchema)]
#[serde(rename_all = "camelCase")]
pub struct PassportDto {
    pub series: String,
    pub number: String,
    pub issued_by: String,
    pub issue_date: String,
}

#[derive(Debug, Clone, Serialize, Deserialize, ToSchema)]
#[serde(rename_all = "camelCase")]
pub struct PostalAddressDto {
    pub raw: String,
    #[serde(default)]
    pub suggestion_id: Option<String>,
}

#[derive(Debug, Clone, Serialize, Deserialize, ToSchema)]
#[serde(rename_all = "camelCase")]
pub struct EmployerInfoDto {
    pub name: String,
    #[serde(default)]
    pub suggestion_id: Option<String>,
}

#[derive(Debug, Clone, Serialize, Deserialize, ToSchema)]
#[serde(rename_all = "camelCase")]
pub struct VehicleInfoDto {
    pub brand: String,
    pub model: String,
    #[serde(default)]
    pub year: Option<i32>,
    #[serde(default)]
    pub is_new: bool,
}

#[derive(Debug, Clone, Serialize, Deserialize, ToSchema, Default)]
#[serde(rename_all = "SCREAMING_SNAKE_CASE")]
pub enum ConsumerPurposeDto {
    #[default]
    PersonalNeeds,
    Repair,
    Education,
    Medicine,
    Refinance,
    Other,
}

#[derive(Debug, Clone, Serialize, Deserialize, ToSchema)]
#[serde(tag = "type")]
pub enum ApplicationPayloadDto {
    #[serde(rename = "ConsumerCreditPayload")]
    ConsumerCreditPayload {
        #[serde(rename = "applicationType")]
        application_type: ApplicationTypeDto,
        applicant: ApplicantDto,
        #[serde(rename = "monthlyIncome")]
        monthly_income: MoneyDto,
        amount: MoneyDto,
        #[serde(rename = "termMonths")]
        term_months: i32,
        #[serde(default)]
        purpose: ConsumerPurposeDto,
        #[serde(default)]
        employer: Option<EmployerInfoDto>,
        #[serde(default)]
        comment: Option<String>,
    },
    #[serde(rename = "CreditCardPayload")]
    CreditCardPayload {
        #[serde(rename = "applicationType")]
        application_type: ApplicationTypeDto,
        applicant: ApplicantDto,
        #[serde(rename = "monthlyIncome")]
        monthly_income: MoneyDto,
        #[serde(rename = "desiredLimit")]
        desired_limit: MoneyDto,
        #[serde(default)]
        employer: Option<EmployerInfoDto>,
        #[serde(default)]
        #[serde(rename = "productName")]
        product_name: Option<String>,
    },
    #[serde(rename = "MortgagePayload")]
    MortgagePayload {
        #[serde(rename = "applicationType")]
        application_type: ApplicationTypeDto,
        applicant: ApplicantDto,
        #[serde(rename = "monthlyIncome")]
        monthly_income: MoneyDto,
        amount: MoneyDto,
        #[serde(rename = "termMonths")]
        term_months: i32,
        #[serde(rename = "propertyPrice")]
        property_price: MoneyDto,
        #[serde(rename = "downPayment")]
        down_payment: MoneyDto,
        #[serde(default)]
        #[serde(rename = "propertyAddress")]
        property_address: Option<PostalAddressDto>,
        #[serde(default)]
        employer: Option<EmployerInfoDto>,
        #[serde(default)]
        #[serde(rename = "hasCoBorrower")]
        has_co_borrower: bool,
    },
    #[serde(rename = "AutoLoanPayload")]
    AutoLoanPayload {
        #[serde(rename = "applicationType")]
        application_type: ApplicationTypeDto,
        applicant: ApplicantDto,
        #[serde(rename = "monthlyIncome")]
        monthly_income: MoneyDto,
        amount: MoneyDto,
        #[serde(rename = "termMonths")]
        term_months: i32,
        #[serde(rename = "vehiclePrice")]
        vehicle_price: MoneyDto,
        #[serde(rename = "downPayment")]
        down_payment: MoneyDto,
        vehicle: VehicleInfoDto,
        #[serde(default)]
        dealer: Option<String>,
        #[serde(default)]
        #[serde(rename = "dealerSuggestionId")]
        dealer_suggestion_id: Option<String>,
        #[serde(default)]
        employer: Option<EmployerInfoDto>,
    },
}

#[derive(Debug, Clone, Serialize, Deserialize, ToSchema)]
#[serde(rename_all = "camelCase")]
pub struct CreateApplicationRequestDto {
    #[serde(rename = "type")]
    pub app_type: ApplicationTypeDto,
    pub payload: ApplicationPayloadDto,
}

#[derive(Debug, Clone, Serialize, Deserialize, ToSchema)]
pub struct ListApplicationsResponseDto {
    pub items: Vec<ApplicationDto>,
}
