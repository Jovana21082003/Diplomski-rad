import {Injectable} from '@angular/core';

@Injectable({
  providedIn: 'root'
})
export class ConfigService {

  private _api_url = 'http://localhost:8082/api';
  private _auth_url = 'http://localhost:8082/auth';
  private _user_url = this._api_url + '/user';

  private _login_url = this._auth_url + '/login';

  get login_url(): string {
    return this._login_url;
  }

  private _whoami_url = this._api_url + '/whoami';

  get whoami_url(): string {
    return this._whoami_url;
  }

  private _users_url = this._user_url + '/all';

  get users_url(): string {
    return this._users_url;
  }

  private _foo_url = this._api_url + '/foo';
  private _patients_url = this._api_url + '/patients';
  private _employees_url = this._api_url + '/employees';
  private _departments_url = this._api_url + '/departments';
  private _rooms_url = this._api_url + '/rooms';
  private _examinations_url = this._api_url + '/examinations';
  private _examination_types_url = this._api_url + '/examination-types';
  private _operations_url = this._api_url + '/operations';
  private _literature_url = this._api_url + '/literature';
  private _pediatric_dosage_url = this._api_url + '/pediatric-dosage';

  get foo_url(): string {
    return this._foo_url;
  }

  private _signup_url = this._auth_url + '/signup';

  get signup_url(): string {
    return this._signup_url;
  }

  get patients_url(): string {
    return this._patients_url;
  }

  get employees_url(): string {
    return this._employees_url;
  }

  get departments_url(): string {
    return this._departments_url;
  }

  get rooms_url(): string {
    return this._rooms_url;
  }

  get examinations_url(): string {
    return this._examinations_url;
  }

  get examination_types_url(): string {
    return this._examination_types_url;
  }

  get operations_url(): string {
    return this._operations_url;
  }

  get literature_url(): string {
    return this._literature_url;
  }

  get pediatric_dosage_url(): string {
    return this._pediatric_dosage_url;
  }

}
