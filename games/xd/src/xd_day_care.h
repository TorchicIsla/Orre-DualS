#ifndef XD_DAY_CARE_H
#define XD_DAY_CARE_H

#include <string>

namespace xd::daycare {

void Frame();
std::string Do(const std::string& cmd, bool safe, bool& ok, bool& done);
std::string Json();

}

#endif
